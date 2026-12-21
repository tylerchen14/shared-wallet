package com.tyler.shared_wallet.notification.dto;

import com.tyler.shared_wallet.notification.enums.NotificationEnums.NotificationType;
import java.time.Instant;

public record NotificationResponse(
    String id,
    WalletItem wallet,
    NotificationType type,
    String message,
    Instant readAt,
    Instant createdAt,
    Instant updatedAt) {

  public record WalletItem(String id, String name, Integer lowBalanceThreshold) {}
}
