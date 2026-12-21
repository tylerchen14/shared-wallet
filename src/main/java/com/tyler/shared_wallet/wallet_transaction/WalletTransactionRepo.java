package com.tyler.shared_wallet.wallet_transaction;

import com.tyler.shared_wallet.wallet_transaction.enums.WalletTransactionEnums.TransactionType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WalletTransactionRepo
    extends JpaSpecificationExecutor<WalletTransaction>, JpaRepository<WalletTransaction, String> {

  boolean existsByReversalOf_Id(String transactionId);

  @Query(
      """
      SELECT COALESCE(
          SUM(
              CASE
                  WHEN t.type = :topUp THEN t.amount
                  WHEN t.type = :expense THEN -t.amount
                  ELSE 0
              END
          ), 0)
      FROM WalletTransaction t
      WHERE t.wallet.id = :walletId
      """)
  long calculateBalanceByWalletId(
      @Param("walletId") String walletId,
      @Param("topUp") TransactionType topUp,
      @Param("expense") TransactionType expense);

  @Query(
      """
      SELECT t.wallet.id
      FROM WalletTransaction t
      WHERE t.id = :transactionId
      """)
  Optional<String> findWalletIdByTransactionId(@Param("transactionId") String transactionId);
}
