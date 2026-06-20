package com.minimall.api.service;

import com.minimall.api.common.ApiException;
import com.minimall.api.domain.AppUser;
import com.minimall.api.domain.Role;
import com.minimall.api.dto.AuthDtos.AuthResponse;
import com.minimall.api.dto.AuthDtos.LoginRequest;
import com.minimall.api.dto.AuthDtos.RegisterRequest;
import com.minimall.api.repository.RoleRepository;
import com.minimall.api.repository.UserRepository;
import com.minimall.api.security.JwtService;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;

  public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
    this.passwordEncoder = passwordEncoder;
    this.authenticationManager = authenticationManager;
    this.jwtService = jwtService;
  }

  @Transactional
  public AuthResponse register(RegisterRequest request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
    }
    Role customerRole = roleRepository.findByCode("CUSTOMER")
      .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Customer role is missing"));
    AppUser user = new AppUser();
    user.setEmail(request.email());
    user.setNickname(request.nickname());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setRoles(Set.of(customerRole));
    userRepository.save(user);
    return response(user);
  }

  public AuthResponse login(LoginRequest request) {
    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
    AppUser user = userRepository.findByEmail(request.email())
      .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
    return response(user);
  }

  private AuthResponse response(AppUser user) {
    return new AuthResponse(
      jwtService.createToken(user),
      user.getId(),
      user.getEmail(),
      user.getNickname(),
      user.getRoles().stream().map(Role::getCode).sorted().toList()
    );
  }
}

