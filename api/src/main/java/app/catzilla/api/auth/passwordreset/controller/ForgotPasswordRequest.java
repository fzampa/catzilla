package app.catzilla.api.auth.passwordreset.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The email is trimmed before validation. */
record ForgotPasswordRequest(
        @NotBlank @Email @Size(max = 320) String email) {

    ForgotPasswordRequest {
        email = email == null ? null : email.strip();
    }
}
