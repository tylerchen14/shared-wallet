package com.tyler.shared_wallet.outbox;

import com.tyler.shared_wallet.base.BaseEntity;
import com.tyler.shared_wallet.outbox.enums.OutboxEnums.OutboxStatus;
import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "outbox_event")
public class OutboxEvent extends BaseEntity {

  @Id
  @Column(nullable = false, updatable = false)
  private String id;

  @Column(nullable = false)
  private String eventType;

  @Column(nullable = false)
  private String aggregateId;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(nullable = false, columnDefinition = "jsonb")
  private String payload;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OutboxStatus status = OutboxStatus.PENDING;

  @Column(nullable = false)
  private Integer retryCount = 0;

  private Instant publishedAt;

  protected OutboxEvent() {}

  public OutboxEvent(String id, String eventType, String aggregateId, String payload) {
    this.id = id;
    this.eventType = eventType;
    this.aggregateId = aggregateId;
    this.payload = payload;
  }

  public String getId() {
    return id;
  }

  public String getEventType() {
    return eventType;
  }

  public String getAggregateId() {
    return aggregateId;
  }

  public String getPayload() {
    return payload;
  }

  public OutboxStatus getStatus() {
    return status;
  }

  public Integer getRetryCount() {
    return retryCount;
  }

  public Instant getPublishedAt() {
    return publishedAt;
  }

  public void markPublished() {
    this.status = OutboxStatus.PUBLISHED;
    this.publishedAt = Instant.now();
  }

  public void incrementRetryCount() {
    this.retryCount++;
  }

  public void markFailed() {
    this.status = OutboxStatus.FAILED;
  }
}
