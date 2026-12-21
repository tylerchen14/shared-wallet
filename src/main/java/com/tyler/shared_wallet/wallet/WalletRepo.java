package com.tyler.shared_wallet.wallet;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WalletRepo
    extends JpaSpecificationExecutor<Wallet>, JpaRepository<Wallet, String> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      """
      SELECT w
      FROM Wallet w
      WHERE w.id = :walletId
      """)
  Optional<Wallet> findByIdForUpdate(@Param("walletId") String walletId);
}
