package com.tyler.shared_wallet.user;

import com.tyler.shared_wallet.user.dto.UserRequest;
import com.tyler.shared_wallet.user.dto.UserResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

  @PostMapping
  public UserResponse create(@Valid @RequestBody UserRequest.CREATE data) {
    return service.create(data);
  }

  @PatchMapping("/me")
  public UserResponse updateMe(@Valid @RequestBody UserRequest.UPDATE data) {
    return service.update("currentId", data);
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
