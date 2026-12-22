package app.catzilla.api.emailverification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import app.catzilla.api.TestcontainersConfiguration;
import app.catzilla.api.shared.security.OpaqueTokens;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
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

/** Email verification links end to end, over HTTP, against a real PostgreSQL. */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class EmailVerificationApiIntegrationTest {

    private static final String PASSWORD = "correct horse battery";

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    @MockitoBean
    VerificationLinkSender sender;

    RestClient client;

    @BeforeEach
    void createClient() {
        client = RestClient.builder()
                .baseUrl("http://localhost:" + port + "/api")
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {})
                .build();
    }

    @Test
    void signUpSendsALinkToTheAppThatVerifiesTheEmail() {
        String email = uniqueEmail();
        register(email);

        URI link = sentLink(email);
        assertThat(link.toString()).startsWith("http://localhost:8081/verify-email?token=");
        assertThat(emailVerified(email)).isFalse();
        assertThat(login(email).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ResponseEntity<Map> verified = verifyEmail(tokenOf(link));

        assertThat(verified.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(emailVerified(email)).isTrue();
        ResponseEntity<Map> login = login(email);
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(me((String) login.getBody().get("accessToken")).getBody()).containsEntry("emailVerified", true);
    }

    @Test
    void confirmingTheSameLinkAgainStillSucceeds() {
        String email = uniqueEmail();
        register(email);
        String token = tokenOf(sentLink(email));

        assertThat(verifyEmail(token).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(verifyEmail(token).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void storesOnlyAHashOfTheToken() {
        String email = uniqueEmail();
        register(email);
        String token = tokenOf(sentLink(email));

        String stored = jdbc.queryForObject(
                "select token_hash from email_verification_tokens where email = ?", String.class, email);

        assertThat(stored).isEqualTo(OpaqueTokens.hash(token)).isNotEqualTo(token);
    }

    @Test
    void rejectsAnUnknownToken() {
        ResponseEntity<Map> response = verifyEmail(OpaqueTokens.generate());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response.getBody()).containsEntry("detail", "This verification link is invalid or has expired.");
    }

    @Test
    void rejectsAnExpiredLink() {
        String email = uniqueEmail();
        register(email);
        String token = tokenOf(sentLink(email));
        jdbc.update(
                "update email_verification_tokens set expires_at = now() - interval '1 minute' where email = ?", email);

        assertThat(verifyEmail(token).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(emailVerified(email)).isFalse();
    }

    @Test
    void rejectsALinkSentToAnAddressTheUserNoLongerHas() {
        String email = uniqueEmail();
        register(email);
        String token = tokenOf(sentLink(email));
        String newEmail = uniqueEmail();
        jdbc.update("update users set email = ? where email = ?", newEmail, email);

        assertThat(verifyEmail(token).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(emailVerified(newEmail)).isFalse();
    }

    @Test
    void sendsNothingWhenTheEmailAlreadyHasAnAccount() {
        String email = uniqueEmail();
        register(email);

        ResponseEntity<Map> duplicate = client.post()
                .uri("/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "password", PASSWORD, "displayName", "Someone else"))
                .retrieve()
                .toEntity(Map.class);

        assertThat(duplicate.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        verify(sender, never()).send(eq(email), eq("Someone else"), any());
    }

    @Test
    void validatesTheRequest() {
        assertThat(verifyEmail(" ").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private void register(String email) {
        ResponseEntity<Map> response = client.post()
                .uri("/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "password", PASSWORD, "displayName", "Ana"))
                .retrieve()
                .toEntity(Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    private ResponseEntity<Map> login(String email) {
        return client.post()
                .uri("/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "password", PASSWORD))
                .retrieve()
                .toEntity(Map.class);
    }

    private URI sentLink(String email) {
        ArgumentCaptor<URI> link = ArgumentCaptor.forClass(URI.class);
        verify(sender).send(eq(email), eq("Ana"), link.capture());
        return link.getValue();
    }

    private static String tokenOf(URI link) {
        return UriComponentsBuilder.fromUri(link).build().getQueryParams().getFirst("token");
    }

    private ResponseEntity<Map> verifyEmail(String token) {
        return client.post()
                .uri("/v1/auth/verify-email")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("token", token))
                .retrieve()
                .toEntity(Map.class);
    }

    private boolean emailVerified(String email) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject("select email_verified from users where email = ?", Boolean.class, email));
    }

    private ResponseEntity<Map> me(String accessToken) {
        return client.get()
                .uri("/v1/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .toEntity(Map.class);
    }

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }
}
