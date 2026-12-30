package app.catzilla.api.auth.emailverification.service;

import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for email verification links.
 *
 * @param appBaseUrl where people open the app, for example {@code https://catzilla.example}. The link points to the
 *     app's {@code /verify-email} page, which confirms the token with a POST; a link straight to the API would be
 *     used up by mail scanners that open links in advance.
 * @param tokenTtl how long a link stays valid
 */
@ConfigurationProperties("catzilla.email-verification")
public record EmailVerificationProperties(URI appBaseUrl, Duration tokenTtl) {}
