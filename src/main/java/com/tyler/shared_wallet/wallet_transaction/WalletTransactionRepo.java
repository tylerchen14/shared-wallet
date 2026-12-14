package com.tyler.shared_wallet.wallet_transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WalletTransactionRepo
    extends JpaSpecificationExecutor<WalletTransaction>, JpaRepository<WalletTransaction, String> {

  boolean existsByReversalOf_Id(String transactionId);
}
