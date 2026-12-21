package com.tyler.shared_wallet.notification.dto;

import com.tyler.shared_wallet.notification.enums.NotificationEnums.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;

public class NotificationRequest {

  @Schema(name = "NotificationRequestSearch")
  public record SEARCH(NotificationType type, Boolean unreadOnly) {}
}
