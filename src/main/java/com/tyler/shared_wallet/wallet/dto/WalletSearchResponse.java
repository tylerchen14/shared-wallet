package com.tyler.shared_wallet.wallet.dto;

import java.util.List;

public record WalletSearchResponse(
    String id,
    String name,
    Integer lowBalanceThreshold,
    long balance,
    List<WalletResponse.TransactionItem> transactions,
    List<WalletResponse.MemberItem> members) {}
