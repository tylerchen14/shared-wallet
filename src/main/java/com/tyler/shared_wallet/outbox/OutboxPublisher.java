package com.tyler.shared_wallet.outbox;

import com.tyler.shared_wallet.config.ApplicationProperties;
import com.tyler.shared_wallet.outbox.enums.OutboxEnums.OutboxStatus;
import com.tyler.shared_wallet.wallet.event.WalletEventPublisher;
import com.tyler.shared_wallet.wallet.event.WalletLowBalanceEvent;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class OutboxPublisher {

  private final ApplicationProperties config;

  private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

  private final OutboxRepo repo;
  private final ObjectMapper objectMapper;
  private final WalletEventPublisher publisher;

  public OutboxPublisher(
      OutboxRepo repo,
      ObjectMapper objectMapper,
      WalletEventPublisher publisher,
      ApplicationProperties config) {

    this.repo = repo;
    this.objectMapper = objectMapper;
    this.publisher = publisher;
    this.config = config;
  }

  @Scheduled(fixedDelayString = "${app.outbox.retry-interval-ms}")
  public void publishPendingEvents() {
    List<OutboxEvent> events = repo.findTop100ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);

    for (OutboxEvent event : events) {

      try {

        switch (event.getEventType()) {
          case "wallet.balance.low" -> {
            WalletLowBalanceEvent payload =
                objectMapper.readValue(event.getPayload(), WalletLowBalanceEvent.class);

            publisher.publish(payload);
          }

          default -> throw new IllegalArgumentException("不支援的事件類型: " + event.getEventType());
        }

        event.markPublished();

      } catch (Exception e) {

        event.incrementRetryCount();

        if (event.getRetryCount() >= config.outbox().maxRetries()) {
          event.markFailed();
        }

        log.error("Outbox 事件發送失敗：{}", event.getId(), e);
      }

      repo.save(event);
    }
  }
}
