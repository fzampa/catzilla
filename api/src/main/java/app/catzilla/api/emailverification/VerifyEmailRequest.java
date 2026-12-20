package app.catzilla.api.emailverification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The token from the link's {@code token} query parameter. */
record VerifyEmailRequest(@NotBlank @Size(max = 100) String token) {}
