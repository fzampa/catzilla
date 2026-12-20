package app.catzilla.api.emailverification;

import java.net.URI;

/** Published when a link is created, so it is only sent once the user and token are committed. */
record VerificationLinkCreated(String email, String displayName, URI link) {}
