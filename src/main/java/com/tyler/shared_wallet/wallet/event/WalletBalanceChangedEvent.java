package com.tyler.shared_wallet.wallet.event;

import java.time.Instant;

public record WalletBalanceChangedEvent(
    String eventId,
    String walletId,
    long previousBalance,
    long currentBalance,
    Integer lowBalanceThreshold,
    Instant occurredAt) {}
