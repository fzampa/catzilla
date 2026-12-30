package app.catzilla.api.shared.ratelimit;

import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/** 429 with a {@code Retry-After} header in seconds. */
public final class TooManyAttemptsException extends ErrorResponseException {

    public TooManyAttemptsException(String title, String detail, Duration retryAfter) {
        super(HttpStatus.TOO_MANY_REQUESTS, problem(title, detail), null);
        getHeaders().set(HttpHeaders.RETRY_AFTER, Long.toString(Math.max(1, retryAfter.toSeconds())));
    }

    private static ProblemDetail problem(String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, detail);
        problem.setTitle(title);
        return problem;
    }
}
