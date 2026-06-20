package com.minimall.api.service;

import com.minimall.api.common.ApiException;
import com.minimall.api.domain.AppUser;
import com.minimall.api.domain.CartItem;
import com.minimall.api.domain.ProductSku;
import com.minimall.api.dto.CartDtos.AddCartItemRequest;
import com.minimall.api.dto.CartDtos.CartItemResponse;
import com.minimall.api.dto.CartDtos.CartResponse;
import com.minimall.api.dto.CartDtos.UpdateCartItemRequest;
import com.minimall.api.repository.CartItemRepository;
import com.minimall.api.repository.ProductSkuRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
  private final CartItemRepository cartItemRepository;
  private final ProductSkuRepository skuRepository;

  public CartService(CartItemRepository cartItemRepository, ProductSkuRepository skuRepository) {
    this.cartItemRepository = cartItemRepository;
    this.skuRepository = skuRepository;
  }

  @Transactional(readOnly = true)
  public CartResponse getCart(AppUser user) {
    var items = cartItemRepository.findByUserIdOrderByUpdatedAtDesc(user.getId()).stream().map(this::toResponse).toList();
    long total = items.stream().filter(CartItemResponse::selected).mapToLong(CartItemResponse::subtotalCents).sum();
    return new CartResponse(items, total);
  }

  @Transactional
  public CartResponse add(AppUser user, AddCartItemRequest request) {
    ProductSku sku = skuRepository.findById(request.skuId())
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SKU not found"));
    int quantity = request.quantity();
    ensureAvailable(sku, quantity);
    CartItem item = cartItemRepository.findByUserAndSku(user, sku).orElseGet(() -> {
      CartItem created = new CartItem();
      created.setUser(user);
      created.setSku(sku);
      created.setQuantity(0);
      created.setSelected(true);
      return created;
    });
    ensureAvailable(sku, item.getQuantity() + quantity);
    item.setQuantity(item.getQuantity() + quantity);
    cartItemRepository.save(item);
    return getCart(user);
  }

  @Transactional
  public CartResponse update(AppUser user, Long id, UpdateCartItemRequest request) {
    CartItem item = cartItemRepository.findById(id)
      .filter(cartItem -> cartItem.getUser().getId().equals(user.getId()))
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart item not found"));
    if (request.quantity() != null) {
      ensureAvailable(item.getSku(), request.quantity());
      item.setQuantity(request.quantity());
    }
    if (request.selected() != null) {
      item.setSelected(request.selected());
    }
    cartItemRepository.save(item);
    return getCart(user);
  }

  @Transactional
  public CartResponse delete(AppUser user, Long id) {
    cartItemRepository.deleteByUserAndId(user, id);
    return getCart(user);
  }

  private void ensureAvailable(ProductSku sku, int quantity) {
    if (quantity < 1 || sku.availableStock() < quantity) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient stock");
    }
  }

  private CartItemResponse toResponse(CartItem item) {
    ProductSku sku = item.getSku();
    var product = sku.getProduct();
    long subtotal = sku.getPriceCents() * item.getQuantity();
    return new CartItemResponse(
      item.getId(),
      product.getId(),
      sku.getId(),
      product.getName(),
      sku.getSkuName(),
      product.getCoverUrl(),
      sku.getPriceCents(),
      item.getQuantity(),
      item.getSelected(),
      subtotal,
      sku.availableStock()
    );
  }
}

