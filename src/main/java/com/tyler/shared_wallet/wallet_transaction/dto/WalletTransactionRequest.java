package com.tyler.shared_wallet.wallet_transaction.dto;

import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public class WalletTransactionRequest {

  @Schema(name = "WalletTransactionSearch")
  public record SEARCH(String id, TransactionType type, String name, Boolean includeReversed) {}

  @Schema(name = "WalletTransactionCreate")
  public record CREATE(List<TransactionItem> transaction) {

    public record TransactionItem(
        TransactionType type, String name, Integer amount, String wallet_id) {}
  }

  @Schema(name = "WalletTransactionUpdate")
  public record UPDATE(TransactionType type, String name, Integer amount, String wallet_id) {}
}
