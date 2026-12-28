CREATE TABLE app_users (
                           user_id        BIGSERIAL PRIMARY KEY,
                           username       VARCHAR(60)  NOT NULL UNIQUE,
                           password_hash  VARCHAR(120) NOT NULL,
                           role           VARCHAR(20)  NOT NULL
                               CHECK (role IN ('ADMIN', 'STAFF', 'HOSPITAL', 'DONOR')),
                           donor_id       VARCHAR(30)  NULL REFERENCES donors(donor_id),
                           hospital_name  VARCHAR(120) NULL,
                           enabled        BOOLEAN      NOT NULL DEFAULT TRUE,
                           created_at_utc TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE refresh_tokens (
                                token_id       BIGSERIAL PRIMARY KEY,
                                user_id        BIGINT       NOT NULL REFERENCES app_users(user_id) ON DELETE CASCADE,
                                token_hash     CHAR(64)     NOT NULL UNIQUE, -- SHA-256 hex digest (never raw token)
                                expires_at_utc TIMESTAMPTZ  NOT NULL,
                                revoked        BOOLEAN      NOT NULL DEFAULT FALSE,
                                created_at_utc TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);