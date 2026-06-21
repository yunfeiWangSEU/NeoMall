package com.minimall.api.security;

import com.minimall.api.domain.Role;
import com.minimall.api.domain.UserStatus;
import com.minimall.api.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MallUserDetailsService implements UserDetailsService {
  private final UserRepository userRepository;

  public MallUserDetailsService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    var user = userRepository.findByEmail(username)
      .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    var authorities = user.getRoles().stream()
      .map(Role::getCode)
      .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
      .toList();
    return new User(user.getEmail(), user.getPasswordHash(), user.getStatus() == UserStatus.ACTIVE, true, true, true, authorities);
  }
}

