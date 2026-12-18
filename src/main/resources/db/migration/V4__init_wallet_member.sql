CREATE TABLE wallet_members (
    id VARCHAR(255) PRIMARY KEY,
    wallet_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,

    CONSTRAINT fk_wallet_members_wallet
        FOREIGN KEY (wallet_id) REFERENCES wallet (id),

    CONSTRAINT fk_wallet_members_user
        FOREIGN KEY (user_id) REFERENCES users (id),

    CONSTRAINT uq_wallet_members_wallet_user
        UNIQUE (wallet_id, user_id),

    CONSTRAINT ck_wallet_members_role
        CHECK (role IN ('OWNER', 'MEMBER'))
);

CREATE INDEX idx_wallet_members_user_id
    ON wallet_members (user_id);