package app.catzilla.api.auth.exception;

import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

/** 429 with a {@code Retry-After} header in seconds. */
public final class TooManyAttemptsException extends ErrorResponseException {

    private TooManyAttemptsException(String title, String detail, Duration retryAfter) {
        super(HttpStatus.TOO_MANY_REQUESTS, AuthExceptions.problem(HttpStatus.TOO_MANY_REQUESTS, title, detail), null);
        getHeaders().set(HttpHeaders.RETRY_AFTER, Long.toString(Math.max(1, retryAfter.toSeconds())));
    }

    public static TooManyAttemptsException signIn(Duration retryAfter) {
        return new TooManyAttemptsException(
                "Too many sign-in attempts", "Too many failed sign-in attempts. Try again later.", retryAfter);
    }

    public static TooManyAttemptsException passwordReset(Duration retryAfter) {
        return new TooManyAttemptsException(
                "Too many password reset requests", "Too many password reset requests. Try again later.", retryAfter);
    }
}
