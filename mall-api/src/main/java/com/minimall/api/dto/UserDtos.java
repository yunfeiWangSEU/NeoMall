package com.minimall.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class UserDtos {
  private UserDtos() {}

  public record UserResponse(Long id, String email, String nickname, String status, List<String> roles, Instant createdAt) {}

  public record AdminCreateUserRequest(
    @NotBlank @Email String email,
    @NotBlank String nickname,
    @NotBlank @Size(min = 6) String password,
    @NotEmpty List<String> roles,
    String status
  ) {}

  public record AdminUpdateUserStatusRequest(@NotBlank String status) {}
}

