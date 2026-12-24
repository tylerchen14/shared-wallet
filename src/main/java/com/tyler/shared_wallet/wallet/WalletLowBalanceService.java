package com.tyler.shared_wallet.wallet;

import com.tyler.shared_wallet.outbox.OutboxService;
import com.tyler.shared_wallet.wallet.event.WalletLowBalanceEvent;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class WalletLowBalanceService {

  private final WalletBalanceService balance_service;

  private final OutboxService outbox_service;

  public WalletLowBalanceService(
      WalletBalanceService balance_service, OutboxService outbox_service) {

    this.balance_service = balance_service;

    this.outbox_service = outbox_service;
  }

  public void checkAndPublish(Wallet wallet, long previousBalance) {

    Integer threshold = wallet.getLowBalanceThreshold();

    if (threshold == null) {
      return;
    }

    long currentBalance = balance_service.calculateBalance(wallet.getId());

    if (previousBalance > threshold && currentBalance <= threshold) {
      publish(wallet, currentBalance);
    }
  }

  public void checkThresholdChangeAndPublish(Wallet wallet, Integer previousThreshold) {

    Integer currentThreshold = wallet.getLowBalanceThreshold();

    if (currentThreshold == null) {
      return;
    }

    long currentBalance = balance_service.calculateBalance(wallet.getId());

    boolean wasLow = previousThreshold != null && currentBalance <= previousThreshold;

    boolean isLow = currentBalance <= currentThreshold;

    if (!wasLow && isLow) {
      publish(wallet, currentBalance);
    }
  }

  public void checkInitialBalanceAndPublish(Wallet wallet) {

    Integer threshold = wallet.getLowBalanceThreshold();

    if (threshold == null) {
      return;
    }

    long currentBalance = balance_service.calculateBalance(wallet.getId());

    if (currentBalance <= threshold) {
      publish(wallet, currentBalance);
    }
  }

  private void publish(Wallet wallet, long currentBalance) {
    WalletLowBalanceEvent event =
        new WalletLowBalanceEvent(
            "event_" + UUID.randomUUID(),
            wallet.getId(),
            currentBalance,
            wallet.getLowBalanceThreshold(),
            Instant.now());

    outbox_service.save(event.eventId(), "wallet.balance.low", event.walletId(), event);
  }
}
