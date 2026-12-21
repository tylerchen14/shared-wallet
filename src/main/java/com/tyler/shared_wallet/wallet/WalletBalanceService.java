package com.tyler.shared_wallet.wallet;

import com.tyler.shared_wallet.wallet_transaction.WalletTransactionRepo;
import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums.TransactionType;
import org.springframework.stereotype.Service;

@Service
public class WalletBalanceService {

  private final WalletTransactionRepo repo;

  public WalletBalanceService(WalletTransactionRepo repo) {
    this.repo = repo;
  }

  public long calculateBalance(String walletId) {

    return repo.calculateBalanceByWalletId(
        walletId, TransactionType.TOP_UP, TransactionType.EXPENSE);
  }
}
