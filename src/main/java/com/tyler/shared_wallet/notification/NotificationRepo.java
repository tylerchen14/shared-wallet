package com.tyler.shared_wallet.notification;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepo
    extends JpaSpecificationExecutor<Notification>, JpaRepository<Notification, String> {

  long countByUser_IdAndReadAtIsNull(String userId);

  Optional<Notification> findByIdAndUser_Id(String id, String userId);

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      """
        UPDATE Notification n
        SET n.readAt = :now,
            n.updatedAt = :now
        WHERE n.user.id = :userId
          AND n.readAt IS NULL

      """)
  int markAllAsRead(@Param("userId") String userId, @Param("now") Instant now);

  @Modifying
  @Query(
      value =
          """
          INSERT INTO processed_notification_event (event_id)
          VALUES (:eventId)
          ON CONFLICT (event_id) DO NOTHING
          """,
      nativeQuery = true)
  int claimEvent(@Param("eventId") String eventId);
}
