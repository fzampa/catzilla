-- Links that confirm a user owns their email address. Like refresh tokens, only a SHA-256 hash
-- of each token is stored, and each token can be used once.
CREATE TABLE email_verification_tokens (
    id         uuid                     PRIMARY KEY,
    user_id    uuid                     NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    -- The address the link was sent to. A link only verifies the user's current email, so a link
    -- for an address the user has since changed proves nothing.
    email      varchar(320)             NOT NULL,
    token_hash varchar(64)              NOT NULL,
    expires_at timestamp with time zone NOT NULL,
    used_at    timestamp with time zone,
    created_at timestamp with time zone NOT NULL,
    CONSTRAINT email_verification_tokens_token_hash_key UNIQUE (token_hash)
);

CREATE INDEX email_verification_tokens_user_id_idx ON email_verification_tokens (user_id);
