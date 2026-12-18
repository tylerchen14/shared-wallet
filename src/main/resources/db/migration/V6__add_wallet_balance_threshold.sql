ALTER TABLE wallet
ADD COLUMN low_balance_threshold INTEGER;

ALTER TABLE wallet
ADD CONSTRAINT chk_wallet_low_balance_threshold
CHECK (low_balance_threshold >= 0);