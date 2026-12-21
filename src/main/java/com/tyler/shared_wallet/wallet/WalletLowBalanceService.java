package com.tyler.shared_wallet.wallet;

import org.springframework.stereotype.Service;

@Service
public class WalletLowBalanceService {

  private final WalletBalanceService balance_service;

  public WalletLowBalanceService(WalletBalanceService balance_service) {
    this.balance_service = balance_service;
  }

  public void checkAndPublish(Wallet wallet, long previousBalance) {

    Integer threshold = wallet.getLowBalanceThreshold();

    if (threshold == null) {
      return;
    }

    long currentBalance = balance_service.calculateBalance(wallet.getId());

    if (previousBalance > threshold && currentBalance <= threshold) {}
  }

  public void checkThresholdChangeAndPublish(Wallet wallet, Integer previousThreshold) {

    Integer currentThreshold = wallet.getLowBalanceThreshold();

    if (currentThreshold == null) {
      return;
    }

    long currentBalance = balance_service.calculateBalance(wallet.getId());

    boolean waslow = previousThreshold != null && currentBalance <= previousThreshold;

    boolean isLow = currentBalance <= currentThreshold;

    if (!waslow && isLow) {}
  }

  public void checkInitialBalanceAndPublish(Wallet wallet) {

    Integer threshold = wallet.getLowBalanceThreshold();

    if (threshold == null) {
      return;
    }

    long currentBalance = balance_service.calculateBalance(wallet.getId());

    if (currentBalance <= threshold) {}
  }
}
