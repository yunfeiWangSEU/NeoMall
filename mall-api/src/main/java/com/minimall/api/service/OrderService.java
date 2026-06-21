package com.minimall.api.service;

import com.minimall.api.common.ApiException;
import com.minimall.api.domain.AppUser;
import com.minimall.api.domain.CartItem;
import com.minimall.api.domain.CustomerOrder;
import com.minimall.api.domain.InventoryLog;
import com.minimall.api.domain.OrderItem;
import com.minimall.api.domain.OrderStatus;
import com.minimall.api.domain.Payment;
import com.minimall.api.domain.ProductSku;
import com.minimall.api.dto.OrderDtos.CreateOrderRequest;
import com.minimall.api.dto.OrderDtos.OrderItemResponse;
import com.minimall.api.dto.OrderDtos.OrderResponse;
import com.minimall.api.repository.CartItemRepository;
import com.minimall.api.repository.InventoryLogRepository;
import com.minimall.api.repository.OrderRepository;
import com.minimall.api.repository.PaymentRepository;
import com.minimall.api.repository.ProductSkuRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
  private final CartItemRepository cartItemRepository;
  private final OrderRepository orderRepository;
  private final PaymentRepository paymentRepository;
  private final InventoryLogRepository inventoryLogRepository;
  private final ProductSkuRepository productSkuRepository;

  public OrderService(CartItemRepository cartItemRepository, OrderRepository orderRepository, PaymentRepository paymentRepository, InventoryLogRepository inventoryLogRepository, ProductSkuRepository productSkuRepository) {
    this.cartItemRepository = cartItemRepository;
    this.orderRepository = orderRepository;
    this.paymentRepository = paymentRepository;
    this.inventoryLogRepository = inventoryLogRepository;
    this.productSkuRepository = productSkuRepository;
  }

  @Transactional
  public OrderResponse create(AppUser user, CreateOrderRequest request) {
    List<CartItem> selectedItems = cartItemRepository.findByUserIdOrderByUpdatedAtDesc(user.getId()).stream()
      .filter(CartItem::getSelected)
      .toList();
    if (selectedItems.isEmpty()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Select at least one cart item");
    }

    CustomerOrder order = new CustomerOrder();
    order.setOrderNo("MM" + Instant.now().toEpochMilli());
    order.setUser(user);
    order.setStatus(OrderStatus.PENDING_PAYMENT);
    order.setShippingName(request.shippingName());
    order.setShippingPhone(request.shippingPhone());
    order.setShippingAddress(request.shippingAddress());

    long total = 0;
    for (CartItem cartItem : selectedItems) {
      var sku = cartItem.getSku();
      if (sku.availableStock() < cartItem.getQuantity()) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient stock for " + sku.getProduct().getName());
      }
      sku.setLockedStock(sku.getLockedStock() + cartItem.getQuantity());
      InventoryLog log = new InventoryLog();
      log.setSku(sku);
      log.setChangeQuantity(-cartItem.getQuantity());
      log.setReason("ORDER_LOCK");
      log.setRefNo(order.getOrderNo());
      inventoryLogRepository.save(log);

      OrderItem item = new OrderItem();
      item.setOrder(order);
      item.setProductId(sku.getProduct().getId());
      item.setSkuId(sku.getId());
      item.setProductName(sku.getProduct().getName());
      item.setSkuName(sku.getSkuName());
      item.setImageUrl(sku.getProduct().getCoverUrl());
      item.setUnitPriceCents(sku.getPriceCents());
      item.setQuantity(cartItem.getQuantity());
      item.setSubtotalCents(sku.getPriceCents() * cartItem.getQuantity());
      order.getItems().add(item);
      total += item.getSubtotalCents();
    }

    order.setTotalCents(total);
    CustomerOrder saved = orderRepository.save(order);
    cartItemRepository.deleteByUserAndSelectedTrue(user);
    return toResponse(saved);
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> list(AppUser user) {
    return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> listAdmin() {
    return orderRepository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public OrderResponse detail(AppUser user, Long id) {
    return orderRepository.findByUserIdAndId(user.getId(), id)
      .map(this::toResponse)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
  }

  @Transactional(readOnly = true)
  public OrderResponse adminDetail(Long id) {
    return orderRepository.findById(id).map(this::toResponse)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
  }

  @Transactional
  public OrderResponse simulatePay(AppUser user, Long id) {
    CustomerOrder order = orderRepository.findByUserIdAndId(user.getId(), id)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Only pending orders can be paid");
    }
    settlePaidInventory(order);
    order.setStatus(OrderStatus.PAID);
    Payment payment = new Payment();
    payment.setOrder(order);
    payment.setPaymentNo("PAY" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
    payment.setChannel("SIMULATED");
    payment.setAmountCents(order.getTotalCents());
    payment.setStatus("SUCCESS");
    payment.setPaidAt(Instant.now());
    paymentRepository.save(payment);
    return toResponse(orderRepository.save(order));
  }

  @Transactional
  public OrderResponse cancel(AppUser user, Long id) {
    CustomerOrder order = orderRepository.findByUserIdAndId(user.getId(), id)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    if (order.getStatus() == OrderStatus.CANCELLED) {
      return toResponse(order);
    }
    if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Only pending orders can be cancelled");
    }
    releaseLockedInventory(order, "ORDER_CANCELLED");
    order.setStatus(OrderStatus.CANCELLED);
    return toResponse(orderRepository.save(order));
  }

  @Transactional
  public OrderResponse updateStatus(Long id, OrderStatus status) {
    CustomerOrder order = orderRepository.findById(id)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    if (order.getStatus() == OrderStatus.PENDING_PAYMENT && status == OrderStatus.CANCELLED) {
      releaseLockedInventory(order, "ORDER_CANCELLED");
    }
    order.setStatus(status);
    return toResponse(orderRepository.save(order));
  }

  private void settlePaidInventory(CustomerOrder order) {
    for (OrderItem item : order.getItems()) {
      ProductSku sku = productSkuRepository.findById(item.getSkuId())
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SKU not found"));
      if (sku.getLockedStock() < item.getQuantity()) {
        throw new ApiException(HttpStatus.CONFLICT, "Locked stock is inconsistent for " + item.getProductName());
      }
      sku.setLockedStock(sku.getLockedStock() - item.getQuantity());
      sku.setStock(sku.getStock() - item.getQuantity());
      InventoryLog log = new InventoryLog();
      log.setSku(sku);
      log.setChangeQuantity(-item.getQuantity());
      log.setReason("ORDER_PAID");
      log.setRefNo(order.getOrderNo());
      inventoryLogRepository.save(log);
    }
  }

  private void releaseLockedInventory(CustomerOrder order, String reason) {
    for (OrderItem item : order.getItems()) {
      ProductSku sku = productSkuRepository.findById(item.getSkuId())
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SKU not found"));
      sku.setLockedStock(Math.max(0, sku.getLockedStock() - item.getQuantity()));
      InventoryLog log = new InventoryLog();
      log.setSku(sku);
      log.setChangeQuantity(item.getQuantity());
      log.setReason(reason);
      log.setRefNo(order.getOrderNo());
      inventoryLogRepository.save(log);
    }
  }

  private OrderResponse toResponse(CustomerOrder order) {
    return new OrderResponse(
      order.getId(),
      order.getOrderNo(),
      order.getStatus(),
      order.getTotalCents(),
      order.getShippingName(),
      order.getShippingPhone(),
      order.getShippingAddress(),
      order.getCreatedAt(),
      order.getItems().stream().map(this::toItemResponse).toList()
    );
  }

  private OrderItemResponse toItemResponse(OrderItem item) {
    return new OrderItemResponse(
      item.getId(),
      item.getProductId(),
      item.getSkuId(),
      item.getProductName(),
      item.getSkuName(),
      item.getImageUrl(),
      item.getUnitPriceCents(),
      item.getQuantity(),
      item.getSubtotalCents()
    );
  }
}
