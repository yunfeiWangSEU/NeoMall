package com.minimall.api.dto;

import com.minimall.api.domain.ProductStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public final class CatalogDtos {
  private CatalogDtos() {}

  public record CategoryResponse(Long id, String name, String slug, Integer sortOrder) {}

  public record SkuResponse(Long id, String skuName, Long priceCents, Integer stock, Integer availableStock) {}

  public record ProductSummaryResponse(
    Long id,
    String name,
    String slug,
    String subtitle,
    String coverUrl,
    Integer sales,
    ProductStatus status,
    CategoryResponse category,
    Long minPriceCents,
    Integer totalStock,
    Integer availableStock
  ) {}

  public record ProductDetailResponse(
    Long id,
    String name,
    String slug,
    String subtitle,
    String description,
    String coverUrl,
    Integer sales,
    ProductStatus status,
    CategoryResponse category,
    List<String> images,
    List<SkuResponse> skus
  ) {}

  public record AdminCategoryRequest(
    @NotBlank String name,
    @NotBlank String slug,
    @NotNull Integer sortOrder
  ) {}

  public record AdminProductRequest(
    @NotNull Long categoryId,
    @NotBlank String name,
    @NotBlank String slug,
    @NotBlank String subtitle,
    @NotBlank String description,
    @NotBlank String coverUrl,
    @NotNull ProductStatus status,
    @NotBlank String skuName,
    @Min(1) Long priceCents,
    @Min(0) Integer stock
  ) {}

  public record ProductStatusRequest(@NotNull ProductStatus status) {}
}

