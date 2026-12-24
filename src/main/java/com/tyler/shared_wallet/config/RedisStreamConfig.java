package com.tyler.shared_wallet.config;

import com.tyler.shared_wallet.notification.NotificationConsumer;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.StreamReadRequest;

@Configuration
public class RedisStreamConfig {

  public static final String STREAM = "wallet:events";
  public static final String GROUP = "notification_workers";
  public static final String DEAD_LETTER_STREAM = "wallet:events:dead_letter";

  private static final Logger log = LoggerFactory.getLogger(RedisStreamConfig.class);

  @Bean(initMethod = "start", destroyMethod = "stop")
  public StreamMessageListenerContainer<String, MapRecord<String, String, String>>
      notificationStreamContainer(
          RedisConnectionFactory connectionFactory,
          StringRedisTemplate redisTemplate,
          NotificationConsumer notificationConsumer) {

    try {
      redisTemplate.opsForStream().createGroup(STREAM, ReadOffset.from("0-0"), GROUP);

    } catch (DataAccessException e) {

      String message = e.getMostSpecificCause().getMessage();

      if (message == null || !message.contains("BUSYGROUP")) {
        throw e;
      }
    }

    String consumerName = "notification-" + UUID.randomUUID();

    var container = StreamMessageListenerContainer.create(connectionFactory);

    var request =
        StreamReadRequest.builder(StreamOffset.create(STREAM, ReadOffset.lastConsumed()))
            .consumer(Consumer.from(GROUP, consumerName))
            .autoAcknowledge(false)
            .cancelOnError(error -> Thread.currentThread().isInterrupted())
            .errorHandler(error -> {
              log.warn("Redis 讀取失敗，3 秒後重試: {}", error.getMessage());

              try {
                Thread.sleep(3000);
              } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
              }
            })
            .build();

    container.register(request, notificationConsumer);

    return container;
  }
}
