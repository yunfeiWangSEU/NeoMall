package com.minimall.api.service;

import com.minimall.api.common.ApiException;
import com.minimall.api.domain.AppUser;
import com.minimall.api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
  private final UserRepository userRepository;

  public CurrentUserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public AppUser requireUser(Authentication authentication) {
    if (authentication == null || authentication.getName() == null) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Login required");
    }
    return userRepository.findByEmail(authentication.getName())
      .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Login required"));
  }
}

