package com.tyler.shared_wallet.outbox;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxService {

  private final OutboxRepo repo;
  private final ObjectMapper objectMapper;

  public OutboxService(OutboxRepo repo, ObjectMapper objectMapper) {

    this.repo = repo;
    this.objectMapper = objectMapper;
  }

  @Transactional(propagation = Propagation.MANDATORY)
  public void save(String eventId, String eventType, String aggregateId, Object event) {

    try {

      String payload = objectMapper.writeValueAsString(event);

      OutboxEvent outboxEvent = new OutboxEvent(eventId, eventType, aggregateId, payload);

      repo.save(outboxEvent);

    } catch (JacksonException  e) {
      throw new IllegalStateException("Outbox 事件序列化失敗", e);
    }
  }
}
