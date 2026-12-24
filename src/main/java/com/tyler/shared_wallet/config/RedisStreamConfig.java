package com.tyler.shared_wallet.config;

import com.tyler.shared_wallet.notification.NotificationConsumer;
import java.util.UUID;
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

@Configuration
public class RedisStreamConfig {

  public static final String STREAM = "wallet:events";
  public static final String GROUP = "notification_workers";
  public static final String DEAD_LETTER_STREAM = "wallet:events:dead_letter";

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

    container.receive(
        Consumer.from(GROUP, consumerName),
        StreamOffset.create(STREAM, ReadOffset.lastConsumed()),
        notificationConsumer);

    return container;
  }
}
