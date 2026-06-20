package com.minimall.api.dto;

import com.minimall.api.domain.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;

public final class OrderDtos {
  private OrderDtos() {}

  public record CreateOrderRequest(
    @NotBlank String shippingName,
    @NotBlank String shippingPhone,
    @NotBlank String shippingAddress
  ) {}

  public record OrderItemResponse(
    Long id,
    Long productId,
    Long skuId,
    String productName,
    String skuName,
    String imageUrl,
    Long unitPriceCents,
    Integer quantity,
    Long subtotalCents
  ) {}

  public record OrderResponse(
    Long id,
    String orderNo,
    OrderStatus status,
    Long totalCents,
    String shippingName,
    String shippingPhone,
    String shippingAddress,
    Instant createdAt,
    List<OrderItemResponse> items
  ) {}

  public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {}
}

