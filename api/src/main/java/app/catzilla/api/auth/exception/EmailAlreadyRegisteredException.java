package app.catzilla.api.auth.exception;

/**
 * The email already has an account. Not an HTTP error on purpose: the controller answers as if the sign-up had worked,
 * so nobody can use it to find out which emails have accounts.
 */
public final class EmailAlreadyRegisteredException extends RuntimeException {

    public EmailAlreadyRegisteredException() {
        super("Email already registered");
    }
}
