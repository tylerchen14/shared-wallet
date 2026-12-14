package com.tyler.shared_wallet.wallet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WalletRepo
    extends JpaSpecificationExecutor<Wallet>, JpaRepository<Wallet, String> {}
