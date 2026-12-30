package app.catzilla.api.auth.passwordreset.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * @param token the link's {@code token} query parameter
 * @param password the new password, with the same rules as at sign-up
 */
record ResetPasswordRequest(
        @NotBlank @Size(max = 100) String token,
        @NotNull @Size(min = 10, max = 128) String password) {}
