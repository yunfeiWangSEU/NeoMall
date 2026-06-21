package com.minimall.api.controller;

import com.minimall.api.dto.OrderDtos.CreateOrderRequest;
import com.minimall.api.dto.OrderDtos.OrderResponse;
import com.minimall.api.service.CurrentUserService;
import com.minimall.api.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderService orderService;
  private final CurrentUserService currentUserService;

  public OrderController(OrderService orderService, CurrentUserService currentUserService) {
    this.orderService = orderService;
    this.currentUserService = currentUserService;
  }

  @PostMapping
  public OrderResponse create(Authentication authentication, @Valid @RequestBody CreateOrderRequest request) {
    return orderService.create(currentUserService.requireUser(authentication), request);
  }

  @GetMapping
  public List<OrderResponse> list(Authentication authentication) {
    return orderService.list(currentUserService.requireUser(authentication));
  }

  @GetMapping("/{id}")
  public OrderResponse detail(Authentication authentication, @PathVariable Long id) {
    return orderService.detail(currentUserService.requireUser(authentication), id);
  }

  @PostMapping("/{id}/pay")
  public OrderResponse pay(Authentication authentication, @PathVariable Long id) {
    return orderService.simulatePay(currentUserService.requireUser(authentication), id);
  }

  @PostMapping("/{id}/cancel")
  public OrderResponse cancel(Authentication authentication, @PathVariable Long id) {
    return orderService.cancel(currentUserService.requireUser(authentication), id);
  }
}

