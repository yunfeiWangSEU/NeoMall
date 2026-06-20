package com.minimall.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public final class AuthDtos {
  private AuthDtos() {}

  public record RegisterRequest(
    @Email @NotBlank String email,
    @Size(min = 8) String password,
    @NotBlank String nickname
  ) {}

  public record LoginRequest(
    @Email @NotBlank String email,
    @NotBlank String password
  ) {}

  public record AuthResponse(
    String token,
    Long userId,
    String email,
    String nickname,
    List<String> roles
  ) {}
}

