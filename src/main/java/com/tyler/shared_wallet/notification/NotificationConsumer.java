package com.tyler.shared_wallet.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer
    implements StreamListener<String, MapRecord<String, String, String>> {

  private final NotificationService service;

  private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

  public NotificationConsumer(NotificationService service) {
    this.service = service;
  }

  @Override
  public void onMessage(MapRecord<String, String, String> message) {

    var data = message.getValue();

    String eventId = data.get("event_id");
    String walletId = data.get("wallet_id");
    Long balance = Long.valueOf(data.get("balance"));

    log.info("發出低餘額事件: {}", eventId);

    service.createLowBalanceNotifications(eventId, walletId, balance);

    log.info("處理完畢: {}", eventId);
  }
}
