package app.catzilla.api.auth;

import app.catzilla.api.auth.exception.TooManyAttemptsException;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Slows down password guessing by counting failed sign-ins per email and per client IP. */
@Component
class LoginRateLimiter {

    static final int MAX_FAILURES_PER_EMAIL = 5;
    static final int MAX_FAILURES_PER_IP = 20;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final AttemptCounter failures;

    LoginRateLimiter(Clock clock) {
        this.failures = new AttemptCounter(WINDOW, clock);
    }

    /** Throws when either the email or the IP has used up its failed attempts for the current window. */
    void checkAllowed(String normalizedEmail, String clientIp) {
        Optional<Duration> emailWait = failures.retryAfter(emailKey(normalizedEmail), MAX_FAILURES_PER_EMAIL);
        Optional<Duration> ipWait = failures.retryAfter(ipKey(clientIp), MAX_FAILURES_PER_IP);
        Optional<Duration> wait = emailWait.isPresent() && ipWait.isPresent()
                ? Optional.of(max(emailWait.get(), ipWait.get()))
                : emailWait.or(() -> ipWait);
        if (wait.isPresent()) {
            throw new TooManyAttemptsException(wait.get());
        }
    }

    void recordFailure(String normalizedEmail, String clientIp) {
        failures.increment(emailKey(normalizedEmail));
        failures.increment(ipKey(clientIp));
    }

    /** A successful sign-in clears the email's failures; the IP's count stays, as one IP may try many emails. */
    void recordSuccess(String normalizedEmail) {
        failures.clear(emailKey(normalizedEmail));
    }

    private static Duration max(Duration a, Duration b) {
        return a.compareTo(b) >= 0 ? a : b;
    }

    private static String emailKey(String normalizedEmail) {
        return "email:" + normalizedEmail;
    }

    private static String ipKey(String clientIp) {
        return "ip:" + clientIp;
    }
}
