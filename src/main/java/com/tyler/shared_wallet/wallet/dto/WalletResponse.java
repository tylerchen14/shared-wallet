package com.tyler.shared_wallet.wallet.dto;

import com.tyler.shared_wallet.wallet.member.enums.WalletMemberEnums.MemberRole;
import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums.TransactionType;
import java.util.List;

public record WalletResponse(
    String id,
    String name,
    Integer lowBalanceThreshold,
    List<TransactionItem> transactions,
    List<MemberItem> members) {

  public record TransactionItem(
      String id, TransactionType type, String name, Integer amount, String reversalOfId) {}

  public record MemberItem(String userId, String name, MemberRole role) {}
}
