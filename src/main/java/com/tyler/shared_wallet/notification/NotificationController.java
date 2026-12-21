package com.tyler.shared_wallet.notification;

import com.tyler.shared_wallet.notification.dto.NotificationRequest;
import com.tyler.shared_wallet.notification.dto.NotificationSearchResponse;
import com.tyler.shared_wallet.security.CurrentUser;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

  private final NotificationService service;

  public NotificationController(NotificationService service) {
    this.service = service;
  }

  @GetMapping("/me")
  public NotificationSearchResponse searchMe(
      @AuthenticationPrincipal CurrentUser currentUser,
      @ParameterObject @ModelAttribute NotificationRequest.SEARCH data) {
    return service.searchMe(currentUser.getId(), data);
  }

  @PatchMapping("/{notification_id}/read")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void markAsReadMe(
      @AuthenticationPrincipal CurrentUser currentUser,
      @PathVariable("notification_id") String notificationId) {

    service.markAsRead(currentUser.getId(), notificationId);
  }

  @PatchMapping("/me/read-all")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void markAllAsReadMe(@AuthenticationPrincipal CurrentUser currentUser) {

    service.markAllAsRead(currentUser.getId());
  }
}
