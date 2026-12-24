package com.tyler.shared_wallet.wallet.event;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class WalletEventPublisher {

  private static final String STREAM = "wallet:events";
  private final StringRedisTemplate redis;
  private static final Logger log = LoggerFactory.getLogger(WalletEventPublisher.class);

  public WalletEventPublisher(StringRedisTemplate redis) {
    this.redis = redis;
  }

  public void publish(WalletLowBalanceEvent event) {

    Map<String, String> message =
        Map.of(
            "event_id",
            event.eventId(),
            "event_type",
            "wallet.low_balance",
            "wallet_id",
            event.walletId(),
            "balance",
            String.valueOf(event.balance()),
            "threshold",
            String.valueOf(event.threshold()));

    RecordId recordId = redis.opsForStream().add(STREAM, message);

    if (recordId == null) {
      throw new IllegalStateException("Redis 事件發送失敗");
    }

    log.info("Published wallet event: eventId={}, recordId={}", event.eventId(), recordId);
  }
}
