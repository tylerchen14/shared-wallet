package com.tyler.shared_wallet.wallet.dto;

import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;

public class WalletRequest {

  @Schema(name = "WalletRequestSEARCH")
  public record SEARCH(String id, String name) {}

  @Schema(name = "WalletRequestCREATE")
  public record CREATE(
      String name, List<TransactionItem> transactions, Integer lowBalanceThreshold) {

    public record TransactionItem(
        WalletTransactionEnums.TransactionType type, String name, Integer amount) {}
  }

  @Schema(name = "WalletTransactionItem")
  public record CREATE_TRANSACTION(
      WalletTransactionEnums.TransactionType type, String name, Integer amount) {}

  @Schema(name = "WalletRequestAddMembers")
  public record ADD_MEMBERS(@NotEmpty List<@NotBlank String> userIds) {}

  @Schema(name = "WalletRequestUpdateBalance")
  public record UPDATE_THRESHOLD(@NotNull @PositiveOrZero Integer lowBalanceThreshold) {}
}
