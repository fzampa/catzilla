package app.catzilla.api.auth.emailverification.service;

import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Temporary: writes the verification link to the log instead of emailing it, so it can be copied from the console
 * until the API can send email. Anyone who can read the logs can verify any new account with it, so replace it with
 * an email sender before the app is used outside the home.
 */
@Component
class LoggingVerificationLinkSender implements VerificationLinkSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingVerificationLinkSender.class);

    @Override
    public void send(String email, String displayName, URI link) {
        log.info("Email verification link for {} (not emailed yet, open it in the browser): {}", email, link);
    }
}
