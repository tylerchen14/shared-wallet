package com.tyler.shared_wallet.wallet.dto;

import java.util.List;

import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums;

import io.swagger.v3.oas.annotations.media.Schema;

public class WalletRequest {

  @Schema(name = "WalletRequestSEARCH")
  public record SEARCH(String id, String name) {}

  @Schema(name = "WalletRequestCREATE")
  public record CREATE(String name, List<TransactionItem> transactions) {

    public record TransactionItem(
        WalletTransactionEnums.TransactionType type, String name, Integer amount) {}
  }

  @Schema(name="WalletTransactionItem")
  public record CREATE_TRANSACTION(

    WalletTransactionEnums.TransactionType type, String name, Integer amount
  ){}
}
