CREATE TABLE users (
    id            VARCHAR(255) PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    account       VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    last_login    TIMESTAMPTZ,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,

    CONSTRAINT uq_users_account UNIQUE (account)
);