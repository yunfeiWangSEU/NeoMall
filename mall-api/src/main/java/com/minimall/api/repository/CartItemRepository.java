package com.minimall.api.repository;

import com.minimall.api.domain.AppUser;
import com.minimall.api.domain.CartItem;
import com.minimall.api.domain.ProductSku;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
  List<CartItem> findByUserIdOrderByUpdatedAtDesc(Long userId);
  Optional<CartItem> findByUserAndSku(AppUser user, ProductSku sku);
  void deleteByUserAndId(AppUser user, Long id);
  void deleteByUserAndSelectedTrue(AppUser user);
}

