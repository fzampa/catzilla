package app.catzilla.api.auth.exception;

import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

/** 429 with a {@code Retry-After} header in seconds. */
public final class TooManyAttemptsException extends ErrorResponseException {

    public TooManyAttemptsException(Duration retryAfter) {
        super(
                HttpStatus.TOO_MANY_REQUESTS,
                AuthExceptions.problem(
                        HttpStatus.TOO_MANY_REQUESTS, "Too many attempts", "Too many attempts. Try again later."),
                null);
        getHeaders().set(HttpHeaders.RETRY_AFTER, Long.toString(Math.max(1, retryAfter.toSeconds())));
    }
}
