package com.tyler.shared_wallet.notification;

import com.tyler.shared_wallet.notification.dto.NotificationRequest;
import com.tyler.shared_wallet.notification.dto.NotificationResponse;
import com.tyler.shared_wallet.notification.dto.NotificationSearchResponse;
import com.tyler.shared_wallet.notification.enums.NotificationEnums.NotificationType;
import com.tyler.shared_wallet.wallet.member.WalletMember;
import com.tyler.shared_wallet.wallet.member.WalletMemberRepo;
import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {

  private final NotificationRepo repo;
  private final NotificationMapper mapper;

  private final WalletMemberRepo member_repo;

  public NotificationService(
      NotificationRepo repo, NotificationMapper mapper, WalletMemberRepo member_repo) {
    this.repo = repo;
    this.mapper = mapper;
    this.member_repo = member_repo;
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

  @Transactional
  public void createLowBalanceNotifications(String eventId, String walletId, Long balance) {

    if (repo.claimEvent(eventId) == 0) {
      return;
    }

    List<WalletMember> members = member_repo.findAllByWallet_Id(walletId);

    List<Notification> notifications = new ArrayList<>();

    for (WalletMember member : members) {

      Integer threshold = member.getWallet().getLowBalanceThreshold();

      Notification notification =
          new Notification(
              eventId,
              member.getUser(),
              member.getWallet(),
              NotificationType.LOW_BALANCE,
              "錢包餘額不足，目前剩餘" + balance + " 元" + "，請儲值至 " + threshold + " 元");

      notifications.add(notification);
    }

    repo.saveAll(notifications);
  }
}
