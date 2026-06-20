package com.minimall.api.repository;

import com.minimall.api.domain.Product;
import com.minimall.api.domain.ProductStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {
  @Query("""
    select distinct p from Product p
    join fetch p.category
    left join fetch p.skus
    where (:status is null or p.status = :status)
      and (:categoryId is null or p.category.id = :categoryId)
      and (:q is null or lower(p.name) like lower(concat('%', :q, '%')) or lower(p.subtitle) like lower(concat('%', :q, '%')))
  """)
  List<Product> search(@Param("q") String q, @Param("categoryId") Long categoryId, @Param("status") ProductStatus status);
}

