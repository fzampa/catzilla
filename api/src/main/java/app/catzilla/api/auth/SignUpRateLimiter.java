package app.catzilla.api.auth;

import app.catzilla.api.auth.exception.TooManyAttemptsException;
import java.time.Clock;
import java.time.Duration;
import org.springframework.stereotype.Component;

/**
 * Limits sign-ups per client IP, whether they create an account or not. Counting only one kind would reveal which
 * emails have accounts.
 */
@Component
class SignUpRateLimiter {

    static final int MAX_SIGN_UPS_PER_IP = 10;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final AttemptCounter signUps;

    SignUpRateLimiter(Clock clock) {
        this.signUps = new AttemptCounter(WINDOW, clock);
    }

    /** Counts this sign-up, and throws when the IP has already used up its sign-ups for the current window. */
    void recordAttempt(String clientIp) {
        if (signUps.increment(clientIp) > MAX_SIGN_UPS_PER_IP) {
            throw new TooManyAttemptsException(
                    signUps.retryAfter(clientIp, MAX_SIGN_UPS_PER_IP).orElse(WINDOW));
        }
    }
}
