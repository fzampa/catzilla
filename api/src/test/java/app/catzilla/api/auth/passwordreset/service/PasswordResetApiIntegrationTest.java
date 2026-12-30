package app.catzilla.api.auth.passwordreset.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import app.catzilla.api.TestcontainersConfiguration;
import app.catzilla.api.shared.security.OpaqueTokens;
import java.net.URI;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import org.testcontainers.junit.jupiter.Testcontainers;

/** "Forgot password" end to end, over HTTP, against a real PostgreSQL. */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class PasswordResetApiIntegrationTest {

    private static final String OLD_PASSWORD = "correct horse battery";
    private static final String NEW_PASSWORD = "a brand new password";
    /** The limit per email in {@code LoginRateLimiter}. */
    private static final int MAX_FAILED_SIGN_INS = 5;

    private static final AtomicInteger CLIENTS = new AtomicInteger();

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    @MockitoBean
    PasswordResetLinkSender sender;

    RestClient client;

    @BeforeEach
    void createClient() {
        client = RestClient.builder()
                .baseUrl("http://localhost:" + port + "/api")
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {})
                // Each test counts as its own client, so the tests don't use up a shared per-IP limit.
                .defaultHeader("X-Forwarded-For", "10.0.0." + CLIENTS.incrementAndGet())
                .build();
    }

    @Test
    void theLinkReplacesThePasswordAndEndsAllSessions() {
        String email = signedUp();
        String refreshToken = (String) login(email, OLD_PASSWORD).getBody().get("refreshToken");

        assertThat(forgotPassword(" " + email.toUpperCase(Locale.ROOT)).getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);
        URI link = lastLink(email);
        assertThat(link.toString()).startsWith("http://localhost:8081/reset-password?token=");
        assertThat(login(email, OLD_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(resetPassword(tokenOf(link), NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(login(email, OLD_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(login(email, NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(post("/v1/auth/refresh", Map.of("refreshToken", refreshToken))
                        .getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void aLinkWorksOnlyOnce() {
        String email = signedUp();
        forgotPassword(email);
        String token = tokenOf(lastLink(email));
        resetPassword(token, NEW_PASSWORD);

        assertThat(resetPassword(token, "yet another password").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(login(email, NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void aNewLinkReplacesTheEarlierOne() {
        String email = signedUp();
        forgotPassword(email);
        String first = tokenOf(lastLink(email));
        forgotPassword(email);
        String second = tokenOf(lastLink(email));

        assertThat(resetPassword(first, NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resetPassword(second, NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void anUnknownEmailGetsTheSameAnswerButNoLink() {
        String unknown = uniqueEmail();

        assertThat(forgotPassword(unknown).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        verify(sender, never()).send(eq(unknown), any(), any());
    }

    @Test
    void storesOnlyAHashOfTheToken() {
        String email = signedUp();
        forgotPassword(email);

        String stored = jdbc.queryForObject(
                "select token_hash from password_reset_tokens where email = ?", String.class, email);

        assertThat(stored).isEqualTo(OpaqueTokens.hash(tokenOf(lastLink(email))));
    }

    @Test
    void rejectsUnknownAndExpiredLinks() {
        ResponseEntity<Map> unknown = resetPassword(OpaqueTokens.generate(), NEW_PASSWORD);
        assertThat(unknown.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(unknown.getBody()).containsEntry("detail", "This password reset link is invalid or has expired.");

        String email = signedUp();
        forgotPassword(email);
        jdbc.update("update password_reset_tokens set expires_at = now() - interval '1 minute' where email = ?", email);

        assertThat(resetPassword(tokenOf(lastLink(email)), NEW_PASSWORD).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(login(email, OLD_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void rejectsALinkSentToAnAddressTheUserNoLongerHas() {
        String email = signedUp();
        forgotPassword(email);
        String token = tokenOf(lastLink(email));
        jdbc.update("update users set email = ? where email = ?", uniqueEmail(), email);

        assertThat(resetPassword(token, NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void aShortPasswordIsRejectedAndTheLinkStillWorks() {
        String email = signedUp();
        forgotPassword(email);
        String token = tokenOf(lastLink(email));

        assertThat(resetPassword(token, "too-short").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resetPassword(token, NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void usingTheLinkVerifiesTheEmail() {
        String email = uniqueEmail();
        register(email);
        assertThat(login(email, OLD_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        forgotPassword(email);
        resetPassword(tokenOf(lastLink(email)), NEW_PASSWORD);

        assertThat(login(email, NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void resettingUnblocksSignInAfterTooManyWrongGuesses() {
        String email = signedUp();
        for (int i = 0; i < MAX_FAILED_SIGN_INS; i++) {
            login(email, "wrong password!");
        }
        assertThat(login(email, OLD_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        forgotPassword(email);
        resetPassword(tokenOf(lastLink(email)), NEW_PASSWORD);

        assertThat(login(email, NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void requestsAreRateLimitedWithOrWithoutAnAccount() {
        for (String email : new String[] {signedUp(), uniqueEmail()}) {
            for (int i = 0; i < PasswordResetRateLimiter.MAX_REQUESTS_PER_EMAIL; i++) {
                assertThat(forgotPassword(email).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
            }

            ResponseEntity<Map> blocked = forgotPassword(email);

            assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            assertThat(blocked.getHeaders().getFirst(HttpHeaders.RETRY_AFTER)).isNotBlank();
        }
    }

    @Test
    void validatesTheRequests() {
        assertThat(forgotPassword("not-an-email").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resetPassword(" ", NEW_PASSWORD).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private void register(String email) {
        assertThat(post("/v1/auth/register", Map.of("email", email, "password", OLD_PASSWORD, "displayName", "Ana"))
                        .getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
    }

    /** Registers and verifies the email directly in the database. */
    private String signedUp() {
        String email = uniqueEmail();
        register(email);
        jdbc.update("update users set email_verified = true where email = ?", email);
        return email;
    }

    private ResponseEntity<Map> login(String email, String password) {
        return post("/v1/auth/login", Map.of("email", email, "password", password));
    }

    private ResponseEntity<Map> forgotPassword(String email) {
        return post("/v1/auth/forgot-password", Map.of("email", email));
    }

    private ResponseEntity<Map> resetPassword(String token, String password) {
        return post("/v1/auth/reset-password", Map.of("token", token, "password", password));
    }

    private ResponseEntity<Map> post(String path, Map<String, String> body) {
        return client.post()
                .uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toEntity(Map.class);
    }

    private URI lastLink(String email) {
        ArgumentCaptor<URI> link = ArgumentCaptor.forClass(URI.class);
        verify(sender, atLeastOnce()).send(eq(email), eq("Ana"), link.capture());
        return link.getValue();
    }

    private static String tokenOf(URI link) {
        return UriComponentsBuilder.fromUri(link).build().getQueryParams().getFirst("token");
    }

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }
}
