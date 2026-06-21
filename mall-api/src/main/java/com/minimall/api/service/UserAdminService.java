package com.minimall.api.service;

import com.minimall.api.common.ApiException;
import com.minimall.api.domain.AppUser;
import com.minimall.api.domain.Role;
import com.minimall.api.domain.UserStatus;
import com.minimall.api.dto.UserDtos.AdminCreateUserRequest;
import com.minimall.api.dto.UserDtos.UserResponse;
import com.minimall.api.repository.RoleRepository;
import com.minimall.api.repository.UserRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAdminService {
  private static final String CUSTOMER_ROLE = "CUSTOMER";
  private static final String ADMIN_ROLE = "ADMIN";
  private static final Set<String> PROTECTED_ADMIN_EMAILS = Set.of("admin@neomall.dev", "admin@minimall.dev");

  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;

  public UserAdminService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional(readOnly = true)
  public List<UserResponse> list() {
    return userRepository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional
  public UserResponse create(AdminCreateUserRequest request) {
    String email = request.email().trim().toLowerCase();
    if (userRepository.existsByEmail(email)) {
      throw new ApiException(HttpStatus.CONFLICT, "邮箱已存在");
    }

    AppUser user = new AppUser();
    user.setEmail(email);
    user.setNickname(request.nickname().trim());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setStatus(resolveStatus(request.status()));
    user.setRoles(resolveRoles(request.roles()));

    return toResponse(userRepository.save(user));
  }

  @Transactional
  public UserResponse updateStatus(Long id, String status) {
    AppUser user = userRepository.findById(id)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "用户不存在"));
    UserStatus nextStatus = resolveStatus(status);

    if (user.getStatus() == nextStatus) {
      return toResponse(user);
    }
    if (nextStatus == UserStatus.DISABLED) {
      guardCanDisable(user);
    }

    user.setStatus(nextStatus);
    return toResponse(userRepository.save(user));
  }

  private UserStatus resolveStatus(String status) {
    if (status == null || status.isBlank()) {
      return UserStatus.ACTIVE;
    }
    try {
      return UserStatus.valueOf(status);
    } catch (IllegalArgumentException exception) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "用户状态不合法");
    }
  }

  private Set<Role> resolveRoles(List<String> roleCodes) {
    Set<Role> roles = new LinkedHashSet<>();
    for (String roleCode : roleCodes) {
      if (!CUSTOMER_ROLE.equals(roleCode) && !ADMIN_ROLE.equals(roleCode)) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "用户角色不合法");
      }
      Role role = roleRepository.findByCode(roleCode)
        .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "角色配置缺失"));
      roles.add(role);
    }
    if (roles.isEmpty()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "至少选择一个角色");
    }
    return roles;
  }

  private void guardCanDisable(AppUser user) {
    if (isProtectedAdmin(user)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "受保护默认管理员不能禁用");
    }
    if (isAdmin(user) && isCurrentUser(user)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "不能禁用当前登录管理员");
    }
    if (isAdmin(user) && user.getStatus() == UserStatus.ACTIVE
      && userRepository.countDistinctByStatusAndRoles_Code(UserStatus.ACTIVE, ADMIN_ROLE) <= 1) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "系统必须至少保留一个可用管理员");
    }
  }

  private boolean isProtectedAdmin(AppUser user) {
    return isAdmin(user) && PROTECTED_ADMIN_EMAILS.contains(user.getEmail().toLowerCase());
  }

  private boolean isAdmin(AppUser user) {
    return user.getRoles().stream().anyMatch(role -> ADMIN_ROLE.equals(role.getCode()));
  }

  private boolean isCurrentUser(AppUser user) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    return authentication != null
      && authentication.getName() != null
      && authentication.getName().equalsIgnoreCase(user.getEmail());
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
