package app.catzilla.api.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

/** Unknown, expired, replaced or already used link, or one sent to an address the user no longer has. */
public final class InvalidPasswordResetLinkException extends ErrorResponseException {

    public InvalidPasswordResetLinkException() {
        super(
                HttpStatus.BAD_REQUEST,
                AuthExceptions.problem(
                        HttpStatus.BAD_REQUEST,
                        "Invalid password reset link",
                        "This password reset link is invalid or has expired."),
                null);
    }
}
