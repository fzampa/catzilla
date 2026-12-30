package app.catzilla.api.auth.emailverification.service;

import java.net.URI;

/** Delivers a verification link to the person who signed up. */
interface VerificationLinkSender {

    void send(String email, String displayName, URI link);
}
