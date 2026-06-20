package com.minimall.api.config;

import com.minimall.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DefaultAccountInitializer {
  @Bean
  CommandLineRunner syncDefaultAccountPasswords(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    return args -> {
      userRepository.findByEmail("customer@minimall.dev").ifPresent(user -> {
        user.setPasswordHash(passwordEncoder.encode("password123"));
        userRepository.save(user);
      });
      userRepository.findByEmail("admin@minimall.dev").ifPresent(user -> {
        user.setPasswordHash(passwordEncoder.encode("admin123"));
        userRepository.save(user);
      });
    };
  }
}

