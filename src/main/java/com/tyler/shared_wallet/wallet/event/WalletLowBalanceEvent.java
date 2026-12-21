package com.tyler.shared_wallet.wallet.event;

import java.time.Instant;

public record WalletLowBalanceEvent(
    String eventId, String walletId, long currentBalance, int threshold, Instant occurredAt) {}
