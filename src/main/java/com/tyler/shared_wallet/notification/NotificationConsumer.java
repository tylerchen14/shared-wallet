package com.tyler.shared_wallet.notification;

import com.tyler.shared_wallet.config.RedisStreamConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer
    implements StreamListener<String, MapRecord<String, String, String>> {

  private final NotificationService service;
  private final StringRedisTemplate redis;

  private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

  public NotificationConsumer(NotificationService service, StringRedisTemplate redis) {
    this.service = service;
    this.redis = redis;
  }

  @Override
  public void onMessage(MapRecord<String, String, String> message) {

    try {
      var data = message.getValue();

      String eventId = data.get("event_id");
      String walletId = data.get("wallet_id");

      String rawBalance = data.get("balance");

      if (eventId == null || walletId == null || rawBalance == null) {
        throw new IllegalArgumentException("事件缺少必要欄位");
      }
      Long balance = Long.valueOf(rawBalance);

      log.info("接收到低餘額事件: {}", eventId);

      service.createLowBalanceNotifications(eventId, walletId, balance);

      Long ack =
          redis
              .opsForStream()
              .acknowledge(message.getStream(), RedisStreamConfig.GROUP, message.getId());

      if (Long.valueOf(1).equals(ack)) {
        log.info("低餘額事件處理完成: {}", eventId);
      } else {
        log.warn("未確認任何 Redis 訊息: {}, ACK: {}", eventId, ack);
      }

    } catch (Exception e) {
      log.error("事件處理失敗: {}", message.getId(), e);
    }
  }
}
