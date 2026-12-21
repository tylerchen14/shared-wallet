package com.tyler.shared_wallet.notification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tyler.shared_wallet.notification.dto.NotificationRequest;
import com.tyler.shared_wallet.notification.dto.NotificationResponse;
import com.tyler.shared_wallet.notification.dto.NotificationSearchResponse;

import jakarta.persistence.criteria.Predicate;

@Service
public class NotificationService {

  private final NotificationRepo repo;
  private final NotificationMapper mapper;

  public NotificationService(NotificationRepo repo, NotificationMapper mapper) {
    this.repo = repo;
    this.mapper = mapper;
  }

  @Transactional(readOnly = true)
  public NotificationSearchResponse searchMe(String userId, NotificationRequest.SEARCH data) {

    Specification<Notification> spec =
        (root, query, cb) -> {
          List<Predicate> conditions = new ArrayList<>();

          conditions.add(cb.equal(root.get("user").get("id"), userId));

          if (data.type() != null) {
            conditions.add(cb.equal(root.get("type"), data.type()));
          }

          if (Boolean.TRUE.equals(data.unreadOnly())) {
            conditions.add(cb.isNull(root.get("readAt")));
          }

          return cb.and(conditions.toArray(Predicate[]::new));
        };

    List<NotificationResponse> notifications =
        repo.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt")).stream()
            .map(mapper::toResponse)
            .toList();

    long unreadCount = repo.countByUser_IdAndReadAtIsNull(userId);

    return new NotificationSearchResponse(unreadCount, notifications);
  }

  @Transactional
  public void markAsRead(String userId, String notificationId) {

    Notification notification =
        repo.findByIdAndUser_Id(notificationId, userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到此通知"));

    notification.markAsRead();
  }

  @Transactional
  public void markAllAsRead(String userId) {

    repo.markAllAsRead(userId, Instant.now());
  }
}
