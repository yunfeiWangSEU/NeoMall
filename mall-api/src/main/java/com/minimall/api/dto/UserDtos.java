package com.minimall.api.dto;

import java.time.Instant;
import java.util.List;

public final class UserDtos {
  private UserDtos() {}

  public record UserResponse(Long id, String email, String nickname, String status, List<String> roles, Instant createdAt) {}
}

