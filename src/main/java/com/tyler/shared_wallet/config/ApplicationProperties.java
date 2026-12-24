package com.tyler.shared_wallet.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record ApplicationProperties(Notification notification, Outbox outbox) {

  public record Notification(
      int maxDeliveryCount,
      long minIdleSeconds,
      long retryIntervalMs,
      int batchSize,
      long commandTimeoutSeconds) {}

  public record Outbox(int maxRetries, long retryIntervalMs) {}
}
