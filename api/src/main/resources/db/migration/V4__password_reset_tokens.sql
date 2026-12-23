-- Links that let a user who forgot their password choose a new one. As with the other tokens, only a
-- SHA-256 hash is stored. A row is deleted when its link is used or replaced by a newer one.
CREATE TABLE password_reset_tokens (
    id         uuid                     PRIMARY KEY,
    user_id    uuid                     NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    -- The address the link was sent to. The link stops working if the user's email changes.
    email      varchar(320)             NOT NULL,
    token_hash varchar(64)              NOT NULL,
    expires_at timestamp with time zone NOT NULL,
    created_at timestamp with time zone NOT NULL,
    CONSTRAINT password_reset_tokens_token_hash_key UNIQUE (token_hash)
);

CREATE INDEX password_reset_tokens_user_id_idx ON password_reset_tokens (user_id);
