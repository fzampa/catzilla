package app.catzilla.api.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

/** Same response for an unknown email and a wrong password. */
public final class InvalidCredentialsException extends ErrorResponseException {

    public InvalidCredentialsException() {
        super(
                HttpStatus.UNAUTHORIZED,
                AuthExceptions.problem(HttpStatus.UNAUTHORIZED, "Invalid credentials", "Invalid email or password."),
                null);
    }
}
