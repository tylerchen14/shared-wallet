package com.tyler.shared_wallet.user.dto;

import com.tyler.shared_wallet.user.enums.UserEnums.UserRole;
import java.time.Instant;

public record UserResponse(
    String id,
    String name,
    String account,
    UserRole role,
    Instant lastLogin,
    Instant createdAt,
    Instant updatedAt) {}
