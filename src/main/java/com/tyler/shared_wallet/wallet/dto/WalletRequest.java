package com.tyler.shared_wallet.wallet.dto;

import java.util.List;

import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class WalletRequest {

  @Schema(name = "WalletRequestSEARCH")
  public record SEARCH(String id, String name) {}

  @Schema(name = "WalletRequestCREATE")
  public record CREATE(
      String name,
      List<TransactionItem> transactions,
      Integer lowBalanceThreshold,
      List<String> memberIds) {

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
