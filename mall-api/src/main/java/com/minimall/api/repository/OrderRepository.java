package com.minimall.api.repository;

import com.minimall.api.domain.CustomerOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
  List<CustomerOrder> findByUserIdOrderByCreatedAtDesc(Long userId);
  Optional<CustomerOrder> findByUserIdAndId(Long userId, Long id);
  Optional<CustomerOrder> findByOrderNo(String orderNo);
}

