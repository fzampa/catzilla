package app.catzilla.api.auth;

import static org.assertj.core.api.Assertions.assertThat;

import app.catzilla.api.TestcontainersConfiguration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Testcontainers;

/** The auth endpoints end to end, over HTTP, against a real PostgreSQL (ADR-004). */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class AuthApiIntegrationTest {

    private static final String PASSWORD = "correct horse battery";
    private static final AtomicInteger LAST_OCTET = new AtomicInteger();

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    RestClient client;

    @BeforeEach
    void createClient() {
        client = RestClient.builder()
                .baseUrl("http://localhost:" + port + "/api")
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {})
                .build();
    }

    @Test
    void registerDoesNotSignIn() {
        ResponseEntity<Map> registered = register(uniqueEmail(), PASSWORD);

        assertThat(registered.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(registered.getBody()).isNull();
        assertThat(registered.getHeaders().get(HttpHeaders.SET_COOKIE)).isNull();
    }

    @Test
    void signInWaitsForTheEmailToBeVerified() {
        String email = uniqueEmail();
        register("  " + email.toUpperCase(java.util.Locale.ROOT) + " ", PASSWORD);

        ResponseEntity<Map> beforeVerifying = login(email, PASSWORD, null);
        assertThat(beforeVerifying.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(beforeVerifying.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(beforeVerifying.getBody())
                .containsEntry("detail", "Invalid email or password. If you just signed up, confirm your email first.")
                .doesNotContainKey("accessToken");

        markEmailVerified(email);
        ResponseEntity<Map> afterVerifying = login(email, PASSWORD, null);

        assertThat(afterVerifying.getStatusCode()).isEqualTo(HttpStatus.OK);
        Map tokens = afterVerifying.getBody();
        assertThat(tokens).containsEntry("tokenType", "Bearer").containsEntry("expiresIn", 900);
        assertThat(tokens.get("refreshToken")).isNotNull();
        ResponseEntity<Map> me = me((String) tokens.get("accessToken"));
        assertThat(me.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(me.getBody())
                .containsEntry("email", email)
                .containsEntry("displayName", "Ana")
                .containsEntry("emailVerified", true);
    }

    @Test
    void storesOnlyASaltedArgon2HashOfThePassword() {
        String email = uniqueEmail();
        register(email, PASSWORD);

        String hash = jdbc.queryForObject(
                "select c.password_hash from password_credentials c join users u on u.id = c.user_id"
                        + " where u.email = ?",
                String.class,
                email);

        assertThat(hash).startsWith("{argon2}$argon2id$").doesNotContain(PASSWORD);
    }

    @Test
    void signingUpWithARegisteredEmailLooksLikeANewSignUpAndChangesNothing() {
        String email = uniqueEmail();
        signedUp(email);

        ResponseEntity<Map> duplicate = register(email.toUpperCase(java.util.Locale.ROOT), "another password");
        ResponseEntity<Map> fresh = register(uniqueEmail(), "another password");

        assertThat(duplicate.getStatusCode()).isEqualTo(HttpStatus.CREATED).isEqualTo(fresh.getStatusCode());
        assertThat(duplicate.getBody()).isNull();
        assertThat(duplicate.getHeaders().headerNames())
                .isEqualTo(fresh.getHeaders().headerNames());
        assertThat(login(email, PASSWORD, null).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login(email, "another password", null).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void signingInAfterSigningUpDoesNotRevealWhetherTheEmailHadAnAccount() {
        String registered = uniqueEmail();
        signedUp(registered);
        String unregistered = uniqueEmail();

        register(registered, "another password");
        register(unregistered, "another password");
        ResponseEntity<Map> registeredLogin = login(registered, "another password", null);
        ResponseEntity<Map> unregisteredLogin = login(unregistered, "another password", null);

        assertThat(registeredLogin.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(unregisteredLogin.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(registeredLogin.getBody()).isEqualTo(unregisteredLogin.getBody());
    }

    @Test
    void tooManySignUpsFromOneIpAreRateLimited() {
        String ip = uniqueIp();
        String registered = uniqueEmail();
        for (int i = 0; i < SignUpRateLimiter.MAX_SIGN_UPS_PER_IP; i++) {
            // Repeats count too, or the limit itself would tell registered emails apart.
            assertThat(register(registered, PASSWORD, ip).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        }

        ResponseEntity<Map> blocked = register(uniqueEmail(), PASSWORD, ip);

        assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(blocked.getHeaders().getFirst(HttpHeaders.RETRY_AFTER)).isNotBlank();
        assertThat(register(uniqueEmail(), PASSWORD, uniqueIp()).getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void validatesRegistration() {
        ResponseEntity<Map> shortPassword = register(uniqueEmail(), "too-short");
        ResponseEntity<Map> notAnEmail = register("not-an-email", PASSWORD);

        assertThat(shortPassword.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(notAnEmail.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void wrongPasswordAndUnknownEmailGetTheSameAnswer() {
        String email = uniqueEmail();
        register(email, PASSWORD);

        ResponseEntity<Map> wrongPassword = login(email, "wrong password!", null);
        ResponseEntity<Map> unknownEmail = login(uniqueEmail(), PASSWORD, null);

        assertThat(wrongPassword.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(unknownEmail.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(wrongPassword.getBody()).isEqualTo(unknownEmail.getBody());
        assertThat(wrongPassword.getBody())
                .containsEntry("detail", "Invalid email or password. If you just signed up, confirm your email first.");
    }

    @Test
    void refreshRotatesTokensAndReuseEndsAllSessions() {
        String email = uniqueEmail();
        String first = (String) signedUp(email).get("refreshToken");

        ResponseEntity<Map> refreshed = refreshWithBody(first);
        assertThat(refreshed.getStatusCode()).isEqualTo(HttpStatus.OK);
        String second = (String) refreshed.getBody().get("refreshToken");
        assertThat(second).isNotEqualTo(first);
        assertThat(me((String) refreshed.getBody().get("accessToken")).getStatusCode())
                .isEqualTo(HttpStatus.OK);

        // The exchanged token is presented again: treat as stolen and revoke everything.
        assertThat(refreshWithBody(first).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(refreshWithBody(second).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void logoutEndsTheSessionAndIsRepeatable() {
        String email = uniqueEmail();
        String refreshToken = (String) signedUp(email).get("refreshToken");

        assertThat(logoutWithBody(refreshToken).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(logoutWithBody(refreshToken).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(refreshWithBody(refreshToken).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void webClientsGetTheRefreshTokenOnlyInAnHttpOnlyCookie() {
        String email = uniqueEmail();
        register(email, PASSWORD);
        markEmailVerified(email);

        ResponseEntity<Map> login = login(email, PASSWORD, "COOKIE");

        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login.getBody()).doesNotContainKey("refreshToken").containsKey("accessToken");
        String setCookie = login.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertThat(setCookie)
                .startsWith(AuthController.REFRESH_COOKIE + "=")
                .contains("Path=/api/v1/auth", "HttpOnly", "Secure", "SameSite=Strict", "Max-Age=2592000");

        String cookie = setCookie.substring(0, setCookie.indexOf(';'));
        ResponseEntity<Map> refreshed = client.post()
                .uri("/v1/auth/refresh")
                .header(HttpHeaders.COOKIE, cookie)
                .retrieve()
                .toEntity(Map.class);
        assertThat(refreshed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(refreshed.getBody()).doesNotContainKey("refreshToken");
        assertThat(refreshed.getHeaders().getFirst(HttpHeaders.SET_COOKIE))
                .startsWith(AuthController.REFRESH_COOKIE + "=")
                .doesNotStartWith(cookie);

        ResponseEntity<Void> logout = client.post()
                .uri("/v1/auth/logout")
                .header(
                        HttpHeaders.COOKIE,
                        Objects.requireNonNull(refreshed.getHeaders().getFirst(HttpHeaders.SET_COOKIE))
                                .split(";")[0])
                .retrieve()
                .toBodilessEntity();
        assertThat(logout.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(logout.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).contains("Max-Age=0");
    }

    @Test
    void protectedEndpointsNeedAValidAccessToken() {
        String token = (String) signedUp(uniqueEmail()).get("accessToken");
        String tampered = token.substring(0, token.length() - 4) + "AAAA";

        assertThat(me(null).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(me(tampered).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(me("not-a-jwt").getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void healthAndApiDocsStayPublic() {
        assertThat(client.get()
                        .uri("/actuator/health")
                        .retrieve()
                        .toBodilessEntity()
                        .getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(client.get()
                        .uri("/v3/api-docs")
                        .retrieve()
                        .toBodilessEntity()
                        .getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void tooManyFailedSignInsAreRateLimited() {
        String email = uniqueEmail();
        register(email, PASSWORD);
        for (int i = 0; i < LoginRateLimiter.MAX_FAILURES_PER_EMAIL; i++) {
            assertThat(login(email, "wrong password!", null).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        ResponseEntity<Map> blocked = login(email, PASSWORD, null);

        assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(blocked.getHeaders().getFirst(HttpHeaders.RETRY_AFTER)).isNotBlank();
    }

    @Test
    void doesNotPublishOAuthProtectedResourceMetadata() {
        ResponseEntity<String> anonymous = client.get()
                .uri("/.well-known/oauth-protected-resource")
                .retrieve()
                .toEntity(String.class);
        assertThat(anonymous.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        String accessToken = (String) signedUp(uniqueEmail()).get("accessToken");
        ResponseEntity<String> signedIn = client.get()
                .uri("/.well-known/oauth-protected-resource")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .toEntity(String.class);
        assertThat(signedIn.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    /** Each sign-up comes from its own IP, so the tests don't use up each other's sign-ups. */
    private ResponseEntity<Map> register(String email, String password) {
        return register(email, password, uniqueIp());
    }

    /** The API trusts X-Forwarded-For from a private address, such as Caddy's or this test's. */
    private ResponseEntity<Map> register(String email, String password, String clientIp) {
        return client.post()
                .uri("/v1/auth/register")
                .header("X-Forwarded-For", clientIp)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "password", password, "displayName", "Ana"))
                .retrieve()
                .toEntity(Map.class);
    }

    /** Registers, verifies the email directly in the database, and signs in with the token in the body. */
    private Map signedUp(String email) {
        assertThat(register(email, PASSWORD).getStatusCode()).isEqualTo(HttpStatus.CREATED);
        markEmailVerified(email);
        ResponseEntity<Map> login = login(email, PASSWORD, null);
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        return login.getBody();
    }

    private void markEmailVerified(String email) {
        jdbc.update("update users set email_verified = true where email = ?", email);
    }

    private ResponseEntity<Map> login(String email, String password, @Nullable String tokenDelivery) {
        Map<String, String> body = new HashMap<>(Map.of("email", email, "password", password));
        if (tokenDelivery != null) {
            body.put("tokenDelivery", tokenDelivery);
        }
        return client.post()
                .uri("/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toEntity(Map.class);
    }

    private ResponseEntity<Map> refreshWithBody(String refreshToken) {
        return client.post()
                .uri("/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("refreshToken", refreshToken))
                .retrieve()
                .toEntity(Map.class);
    }

    private ResponseEntity<Void> logoutWithBody(String refreshToken) {
        return client.post()
                .uri("/v1/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("refreshToken", refreshToken))
                .retrieve()
                .toBodilessEntity();
    }

    private ResponseEntity<Map> me(@Nullable String accessToken) {
        RestClient.RequestHeadersSpec<?> request = client.get().uri("/v1/me");
        if (accessToken != null) {
            request = request.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);
        }
        return request.retrieve().toEntity(Map.class);
    }

    private static String uniqueIp() {
        return "203.0.113." + LAST_OCTET.incrementAndGet();
    }

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }
}
