package app.catzilla.api.auth.passwordreset.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/** Unknown, expired, replaced or already used link, or one sent to an address the user no longer has. */
public final class InvalidPasswordResetLinkException extends ErrorResponseException {

    public InvalidPasswordResetLinkException() {
        super(HttpStatus.BAD_REQUEST, problem(), null);
    }

    private static ProblemDetail problem() {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "This password reset link is invalid or has expired.");
        problem.setTitle("Invalid password reset link");
        return problem;
    }
}
