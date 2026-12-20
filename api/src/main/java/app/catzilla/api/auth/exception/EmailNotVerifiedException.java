package app.catzilla.api.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

/**
 * The email and password are right, but the email hasn't been confirmed yet. Only thrown after the password matches,
 * so it doesn't reveal which emails have accounts.
 */
public final class EmailNotVerifiedException extends ErrorResponseException {

    public EmailNotVerifiedException() {
        super(
                HttpStatus.FORBIDDEN,
                AuthExceptions.problem(
                        HttpStatus.FORBIDDEN,
                        "Email not verified",
                        "Confirm your email with the link we sent you, then sign in."),
                null);
    }
}
