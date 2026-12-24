package com.tyler.shared_wallet.notification;

import com.tyler.shared_wallet.config.ApplicationProperties;
import com.tyler.shared_wallet.config.RedisStreamConfig;
import io.lettuce.core.Consumer;
import io.lettuce.core.XAutoClaimArgs;
import io.lettuce.core.cluster.api.async.RedisClusterAsyncCommands;
import io.lettuce.core.models.stream.ClaimedMessages;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NotificationRetryScheduler {

  private static final Logger log = LoggerFactory.getLogger(NotificationRetryScheduler.class);

  private final StringRedisTemplate redis;
  private final NotificationConsumer consumer;
  private final ApplicationProperties config;

  private final String consumerName = "notification-retry-" + UUID.randomUUID();

  private String cursor = "0-0";

  public NotificationRetryScheduler(
      StringRedisTemplate redis, NotificationConsumer consumer, ApplicationProperties config) {
    this.redis = redis;
    this.consumer = consumer;
    this.config = config;
  }

  @Scheduled(fixedDelayString = "${app.notification.retry-interval-ms}")
  public void retryPendingMessages() {

    try {

      var claimed = claimedMessages();

      if (claimed == null) {
        return;
      }

      cursor = claimed.getId();

      for (var message : claimed.getMessages()) {

        Map<String, String> data = new HashMap<>();

        message
            .getBody()
            .forEach((k, v) ->
                data.put(
                    new String(k, StandardCharsets.UTF_8), new String(v, StandardCharsets.UTF_8)));

        MapRecord<String, String, String> record =
            MapRecord.create(RedisStreamConfig.STREAM, data).withId(RecordId.of(message.getId()));

        long deliveryCount = getDeliveryCount(record.getId());

        if (deliveryCount == 0) {
          continue;
        }

        if (deliveryCount > config.notification().maxDeliveryCount()) {
          moveToDeadLetter(record, deliveryCount);

          continue;
        }

        log.info("重新處理 Pending 訊息: {}, 投遞次數: {}", record.getId(), deliveryCount);

        consumer.onMessage(record);
      }

    } catch (Exception e) {
      log.error("Pending 訊息重試失敗", e);
    }
  }

  @SuppressWarnings("unchecked")
  private ClaimedMessages<byte[], byte[]> claimedMessages() {

    return redis.execute(
        (RedisCallback<ClaimedMessages<byte[], byte[]>>)
            connection -> {
              var commands =
                  (RedisClusterAsyncCommands<byte[], byte[]>) connection.getNativeConnection();

              var args =
                  XAutoClaimArgs.Builder.xautoclaim(
                          Consumer.from(bytes(RedisStreamConfig.GROUP), bytes(consumerName)),
                          Duration.ofSeconds(config.notification().minIdleSeconds()),
                          cursor)
                      .count(config.notification().batchSize());

              return commands
                  .xautoclaim(bytes(RedisStreamConfig.STREAM), args)
                  .toCompletableFuture()
                  .orTimeout(config.notification().commandTimeoutSeconds(), TimeUnit.SECONDS)
                  .join();
            });
  }

  private byte[] bytes(String value) {
    return value.getBytes(StandardCharsets.UTF_8);
  }

  private long getDeliveryCount(RecordId recordId) {

    String id = recordId.getValue();

    var pending =
        redis
            .opsForStream()
            .pending(RedisStreamConfig.STREAM, RedisStreamConfig.GROUP, Range.closed(id, id), 1);

    if (pending == null || pending.size() == 0) {
      return 0;
    }

    return pending.get(0).getTotalDeliveryCount();
  }

  private void moveToDeadLetter(MapRecord<String, String, String> record, long deliveryCount) {

    Map<String, String> data = new HashMap<>(record.getValue());

    data.put("original_stream", record.getStream());
    data.put("original_record_id", record.getId().getValue());
    data.put("delivery_count", String.valueOf(deliveryCount));
    data.put("failed_reason", "超過最大投遞次數");

    RecordId deadLetterId = redis.opsForStream().add(RedisStreamConfig.DEAD_LETTER_STREAM, data);

    if (deadLetterId == null) {
      throw new IllegalStateException("Dead Letter Stream 寫入失敗");
    }

    Long ack =
        redis
            .opsForStream()
            .acknowledge(record.getStream(), RedisStreamConfig.GROUP, record.getId());

    log.warn(
        "事件已轉移至 Dead Letter Stream: {}, deliveryCount: {}, ACK: {}",
        record.getId(),
        deliveryCount,
        ack);
  }
}
