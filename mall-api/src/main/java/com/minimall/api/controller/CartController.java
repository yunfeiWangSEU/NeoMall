package com.minimall.api.controller;

import com.minimall.api.dto.CartDtos.AddCartItemRequest;
import com.minimall.api.dto.CartDtos.CartResponse;
import com.minimall.api.dto.CartDtos.UpdateCartItemRequest;
import com.minimall.api.service.CartService;
import com.minimall.api.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {
  private final CartService cartService;
  private final CurrentUserService currentUserService;

  public CartController(CartService cartService, CurrentUserService currentUserService) {
    this.cartService = cartService;
    this.currentUserService = currentUserService;
  }

  @GetMapping
  public CartResponse cart(Authentication authentication) {
    return cartService.getCart(currentUserService.requireUser(authentication));
  }

  @PostMapping("/items")
  public CartResponse add(Authentication authentication, @Valid @RequestBody AddCartItemRequest request) {
    return cartService.add(currentUserService.requireUser(authentication), request);
  }

  @PutMapping("/items/{id}")
  public CartResponse update(Authentication authentication, @PathVariable Long id, @Valid @RequestBody UpdateCartItemRequest request) {
    return cartService.update(currentUserService.requireUser(authentication), id, request);
  }

  @DeleteMapping("/items/{id}")
  public CartResponse delete(Authentication authentication, @PathVariable Long id) {
    return cartService.delete(currentUserService.requireUser(authentication), id);
  }
}

