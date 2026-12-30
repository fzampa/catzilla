package app.catzilla.api.auth.passwordreset.service;

import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Temporary: writes the reset link to the log instead of emailing it, so it can be copied from the console until the
 * API can send email. Anyone who can read the logs can take over any account with it, so replace it with an email
 * sender before the app is used outside the home.
 */
@Component
class LoggingPasswordResetLinkSender implements PasswordResetLinkSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingPasswordResetLinkSender.class);

    @Override
    public void send(String email, String displayName, URI link) {
        log.info("Password reset link for {} (not emailed yet, open it in the browser): {}", email, link);
    }
}
