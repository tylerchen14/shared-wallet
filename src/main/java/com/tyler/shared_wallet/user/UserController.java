package com.tyler.shared_wallet.user;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.tyler.shared_wallet.security.CurrentUser;
import com.tyler.shared_wallet.user.dto.UserRequest;
import com.tyler.shared_wallet.user.dto.UserResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserService service;

  public UserController(UserService service) {
    this.service = service;
  }

  @GetMapping
  public List<UserResponse> search(@ParameterObject @ModelAttribute UserRequest.SEARCH data) {
    return service.search(data);
  }

  @GetMapping("/me")
  public List<UserResponse> searchMe(@AuthenticationPrincipal CurrentUser currentUser) {

    UserRequest.SEARCH data = new UserRequest.SEARCH(currentUser.getId(), null, null, null);

    return service.search(data);
  }

  @PostMapping
  public UserResponse create(@Valid @RequestBody UserRequest.CREATE data) {
    return service.create(data);
  }

  @PatchMapping("/me")
  public UserResponse updateMe(
      @AuthenticationPrincipal CurrentUser currentUser,
      @Valid @RequestBody UserRequest.UPDATE data) {
    return service.update(currentUser.getId(), data);
  }

  @PatchMapping("/{userId}")
  public UserResponse update(
      @PathVariable("userId") String userId, @Valid @RequestBody UserRequest.UPDATE data) {

    return service.update(userId, data);
  }

  @DeleteMapping("/{userId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteMe(@PathVariable("userId") String userId) {

    service.delete(userId);
  }
}
