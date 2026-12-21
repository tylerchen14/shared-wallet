package com.tyler.shared_wallet.notification;

import com.tyler.shared_wallet.base.BaseEntity;
import com.tyler.shared_wallet.notification.enums.NotificationEnums.NotificationType;
import com.tyler.shared_wallet.user.User;
import com.tyler.shared_wallet.wallet.Wallet;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "notification",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_notification_event_user",
          columnNames = {"event_id", "user_id"})
    },
    indexes = {@Index(name = "idx_notification_user_read", columnList = "user_id, read_at")})
public class Notification extends BaseEntity {

  @Id
  @Column(nullable = false, updatable = false)
  private String id;

  @Column(name = "event_id", nullable = false, updatable = false)
  private String eventId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "wallet_id", nullable = false)
  private Wallet wallet;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private NotificationType type;

  @Column(nullable = false)
  private String message;

  private Instant readAt;

  protected Notification() {}

  public Notification(
      String eventId, User user, Wallet wallet, NotificationType type, String message) {

    this.id = "notif_" + UUID.randomUUID();
    this.eventId = eventId;
    this.user = user;
    this.wallet = wallet;
    this.type = type;
    this.message = message;
  }

  public String getId() {
    return id;
  }

  public String getEventId() {
    return eventId;
  }

  public User getUser() {
    return user;
  }

  public Wallet getWallet() {
    return wallet;
  }

  public NotificationType getType() {
    return type;
  }

  public String getMessage() {
    return message;
  }

  public Instant getReadAt() {
    return readAt;
  }

  public boolean isRead() {

    return this.readAt != null;
  }

  public void markAsRead() {
    if (this.readAt == null) {
      this.readAt = Instant.now();
    }
  }
}
