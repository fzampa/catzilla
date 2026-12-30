package app.catzilla.api.auth.passwordreset.service;

import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for password reset links.
 *
 * @param appBaseUrl where people open the app; the link points to its {@code /reset-password} page
 * @param tokenTtl how long a link stays valid
 */
@ConfigurationProperties("catzilla.password-reset")
record PasswordResetProperties(URI appBaseUrl, Duration tokenTtl) {}
