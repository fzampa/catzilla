package app.catzilla.api.auth.passwordreset.service;

import java.net.URI;

/** Published when a reset link is created, so it is only sent once the token is committed. */
record PasswordResetLinkCreated(String email, String displayName, URI link) {}
