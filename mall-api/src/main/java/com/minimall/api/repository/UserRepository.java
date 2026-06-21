package com.minimall.api.repository;

import com.minimall.api.domain.AppUser;
import com.minimall.api.domain.UserStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<AppUser, Long> {
  Optional<AppUser> findByEmail(String email);
  boolean existsByEmail(String email);
  long countDistinctByStatusAndRoles_Code(UserStatus status, String roleCode);
}

