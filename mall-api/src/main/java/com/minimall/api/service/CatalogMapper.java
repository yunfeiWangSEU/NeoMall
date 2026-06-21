package com.minimall.api.service;

import com.minimall.api.domain.Category;
import com.minimall.api.domain.Product;
import com.minimall.api.domain.ProductSku;
import com.minimall.api.dto.CatalogDtos.CategoryResponse;
import com.minimall.api.dto.CatalogDtos.ProductDetailResponse;
import com.minimall.api.dto.CatalogDtos.ProductSummaryResponse;
import com.minimall.api.dto.CatalogDtos.SkuResponse;
import org.springframework.stereotype.Component;

@Component
public class CatalogMapper {
  public CategoryResponse category(Category category) {
    return new CategoryResponse(category.getId(), category.getName(), category.getSlug(), category.getSortOrder());
  }

  public ProductSummaryResponse productSummary(Product product) {
    Long minPrice = product.getSkus().stream().map(ProductSku::getPriceCents).min(Long::compareTo).orElse(0L);
    Integer totalStock = product.getSkus().stream().mapToInt(ProductSku::getStock).sum();
    Integer availableStock = product.getSkus().stream().mapToInt(ProductSku::availableStock).sum();
    return new ProductSummaryResponse(
      product.getId(),
      product.getName(),
      product.getSlug(),
      product.getSubtitle(),
      product.getCoverUrl(),
      product.getSales(),
      product.getStatus(),
      category(product.getCategory()),
      minPrice,
      totalStock,
      availableStock
    );
  }

  public ProductDetailResponse productDetail(Product product) {
    return new ProductDetailResponse(
      product.getId(),
      product.getName(),
      product.getSlug(),
      product.getSubtitle(),
      product.getDescription(),
      product.getCoverUrl(),
      product.getSales(),
      product.getStatus(),
      category(product.getCategory()),
      product.getImages().stream().map(image -> image.getUrl()).toList(),
      product.getSkus().stream().map(this::sku).toList()
    );
  }

  private SkuResponse sku(ProductSku sku) {
    return new SkuResponse(sku.getId(), sku.getSkuName(), sku.getPriceCents(), sku.getStock(), sku.availableStock());
  }
}

