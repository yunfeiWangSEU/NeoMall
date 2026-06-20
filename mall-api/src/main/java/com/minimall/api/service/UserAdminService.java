package com.minimall.api.service;

import com.minimall.api.domain.AppUser;
import com.minimall.api.domain.Role;
import com.minimall.api.dto.UserDtos.UserResponse;
import com.minimall.api.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAdminService {
  private final UserRepository userRepository;

  public UserAdminService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Transactional(readOnly = true)
  public List<UserResponse> list() {
    return userRepository.findAll().stream().map(this::toResponse).toList();
  }

  private UserResponse toResponse(AppUser user) {
    return new UserResponse(
      user.getId(),
      user.getEmail(),
      user.getNickname(),
      user.getStatus().name(),
      user.getRoles().stream().map(Role::getCode).sorted().toList(),
      user.getCreatedAt()
    );
  }
}

