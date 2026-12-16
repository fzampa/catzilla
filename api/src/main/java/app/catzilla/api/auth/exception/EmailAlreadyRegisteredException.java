package app.catzilla.api.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

public final class EmailAlreadyRegisteredException extends ErrorResponseException {

    public EmailAlreadyRegisteredException() {
        super(
                HttpStatus.CONFLICT,
                AuthExceptions.problem(
                        HttpStatus.CONFLICT, "Email already registered", "An account with this email already exists."),
                null);
    }
}
