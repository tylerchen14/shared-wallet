CREATE TABLE wallet (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE wallet_transaction (
    id VARCHAR(255) PRIMARY KEY,
    type VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    amount INTEGER NOT NULL CHECK (amount > 0),
    wallet_id VARCHAR(255) NOT NULL REFERENCES wallet (id),
    reversal_of_id VARCHAR(255) UNIQUE REFERENCES wallet_transaction (id),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_wallet_transaction_wallet_id ON wallet_transaction (wallet_id);
