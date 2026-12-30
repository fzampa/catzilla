package app.catzilla.api.auth.emailverification.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/** Unknown, expired or already used link, or one sent to an address the user no longer has. */
public final class InvalidVerificationLinkException extends ErrorResponseException {

    public InvalidVerificationLinkException() {
        super(HttpStatus.BAD_REQUEST, problem(), null);
    }

    private static ProblemDetail problem() {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "This verification link is invalid or has expired.");
        problem.setTitle("Invalid verification link");
        return problem;
    }
}
