package com.minimall.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public final class CartDtos {
  private CartDtos() {}

  public record AddCartItemRequest(@NotNull Long skuId, @Min(1) Integer quantity) {}
  public record UpdateCartItemRequest(@Min(1) Integer quantity, Boolean selected) {}

  public record CartItemResponse(
    Long id,
    Long productId,
    Long skuId,
    String productName,
    String skuName,
    String imageUrl,
    Long unitPriceCents,
    Integer quantity,
    Boolean selected,
    Long subtotalCents,
    Integer availableStock
  ) {}

  public record CartResponse(List<CartItemResponse> items, Long selectedTotalCents) {}
}

