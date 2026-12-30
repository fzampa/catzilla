package app.catzilla.api.auth.service;

import app.catzilla.api.shared.ratelimit.FixedWindowCounter;
import app.catzilla.api.shared.ratelimit.TooManyAttemptsException;
import java.time.Clock;
import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

/** Slows down password guessing by counting failed sign-ins per email and per client IP. */
@Component
public class LoginRateLimiter {

    static final int MAX_FAILURES_PER_EMAIL = 5;
    static final int MAX_FAILURES_PER_IP = 20;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final FixedWindowCounter failures;

    LoginRateLimiter(Clock clock) {
        this.failures = new FixedWindowCounter(WINDOW, clock);
    }

    /** Throws when either the email or the IP has used up its failed attempts for the current window. */
    void checkAllowed(String normalizedEmail, String clientIp) {
        Stream.of(
                        failures.retryAfter(emailKey(normalizedEmail), MAX_FAILURES_PER_EMAIL),
                        failures.retryAfter(ipKey(clientIp), MAX_FAILURES_PER_IP))
                .flatMap(Optional::stream)
                .max(Comparator.naturalOrder())
                .ifPresent(wait -> {
                    throw new TooManyAttemptsException(
                            "Too many sign-in attempts", "Too many failed sign-in attempts. Try again later.", wait);
                });
    }

    void recordFailure(String normalizedEmail, String clientIp) {
        failures.increment(emailKey(normalizedEmail));
        failures.increment(ipKey(clientIp));
    }

    /**
     * A successful sign-in or password reset clears the email's failures; the IP's count stays, as one IP may try many
     * emails.
     */
    public void recordSuccess(String normalizedEmail) {
        failures.reset(emailKey(normalizedEmail));
    }

    private static String emailKey(String normalizedEmail) {
        return "email:" + normalizedEmail;
    }

    private static String ipKey(String clientIp) {
        return "ip:" + clientIp;
    }
}
