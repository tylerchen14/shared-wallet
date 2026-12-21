CREATE TABLE notification (
    id VARCHAR(255) PRIMARY KEY,
    event_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    wallet_id VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    message VARCHAR(255) NOT NULL,
    read_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_notification_user
        FOREIGN KEY (user_id) REFERENCES users(id),

    CONSTRAINT fk_notification_wallet
        FOREIGN KEY (wallet_id) REFERENCES wallet(id),

    CONSTRAINT uq_notification_event_user
        UNIQUE (event_id, user_id)
);

CREATE INDEX idx_notification_user_read
    ON notification (user_id, read_at);