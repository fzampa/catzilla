package app.catzilla.api.auth;

import app.catzilla.api.auth.exception.TooManyAttemptsException;
import java.time.Clock;
import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

/**
 * Stops someone from flooding a person with reset links. Every request counts, also for emails without an account, so
 * being blocked doesn't reveal which emails have one.
 */
@Component
class PasswordResetRateLimiter {

    static final int MAX_REQUESTS_PER_EMAIL = 3;
    static final int MAX_REQUESTS_PER_IP = 20;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final FixedWindowCounter requests;

    PasswordResetRateLimiter(Clock clock) {
        this.requests = new FixedWindowCounter(WINDOW, clock);
    }

    /** Counts the request, or throws when the email or the IP has used up its requests for the current window. */
    void recordRequest(String normalizedEmail, String clientIp) {
        String emailKey = "email:" + normalizedEmail;
        String ipKey = "ip:" + clientIp;
        Stream.of(
                        requests.retryAfter(emailKey, MAX_REQUESTS_PER_EMAIL),
                        requests.retryAfter(ipKey, MAX_REQUESTS_PER_IP))
                .flatMap(Optional::stream)
                .max(Comparator.naturalOrder())
                .ifPresent(wait -> {
                    throw TooManyAttemptsException.passwordReset(wait);
                });
        requests.increment(emailKey);
        requests.increment(ipKey);
    }
}
