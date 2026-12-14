package com.tyler.shared_wallet.wallet.dto;

import java.util.List;

import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums.TransactionType;

public record WalletResponse(String id, String name, List<TransactionItem> transactions) {

  public record TransactionItem(
      String id,
      TransactionType type,
      String name,
      Integer amount,
      String reversalOfId
    ) {}
}
