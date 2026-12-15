package com.tyler.shared_wallet.user.dto;

import com.tyler.shared_wallet.user.enums.UserEnums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public class UserRequest {

  @Schema(name = "UserRequestSearch")
  public record SEARCH(String id, String name, String account, String role) {}

  @Schema(name = "UserRequestCreate")
  public record CREATE(
      @NotBlank String name, @NotBlank String account, @NotBlank String password) {}

  @Schema(name = "UserRequestUpdate")
  public record UPDATE(String name, String password, UserRole role) {}
}
