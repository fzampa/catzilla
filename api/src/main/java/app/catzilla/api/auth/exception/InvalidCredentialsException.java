package app.catzilla.api.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

/** Same response for an unknown email, a wrong password and an email that isn't verified yet. */
public final class InvalidCredentialsException extends ErrorResponseException {

    public InvalidCredentialsException() {
        super(
                HttpStatus.UNAUTHORIZED,
                AuthExceptions.problem(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid credentials",
                        "Invalid email or password. If you just signed up, confirm your email first."),
                null);
    }
}
