package app.catzilla.api.auth.passwordreset.service;

import java.net.URI;

/** Delivers a password reset link to the person who asked for it. */
interface PasswordResetLinkSender {

    void send(String email, String displayName, URI link);
}
