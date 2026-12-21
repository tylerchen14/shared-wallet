package com.tyler.shared_wallet.notification.dto;

import java.util.List;

public record NotificationSearchResponse(
    long unreadCount, List<NotificationResponse> notifications) {}
