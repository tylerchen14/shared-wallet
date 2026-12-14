package com.tyler.shared_wallet.wallet_transaction.dto;

import java.time.Instant;

import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums.TransactionType;

public record WalletTransactionResponse(
    String id,
    TransactionType type,
    String name,
    Integer amount,
    WalletItem wallet,
    String reversalOfId,
    Instant createdAt,
    Instant updatedAt) {

  public record WalletItem(String id, String name) {}
}
