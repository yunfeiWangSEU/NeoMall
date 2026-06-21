package com.minimall.api.controller;

import com.minimall.api.dto.CatalogDtos.AdminCategoryRequest;
import com.minimall.api.dto.CatalogDtos.AdminProductRequest;
import com.minimall.api.dto.CatalogDtos.CategoryResponse;
import com.minimall.api.dto.CatalogDtos.ProductDetailResponse;
import com.minimall.api.dto.CatalogDtos.ProductStatusRequest;
import com.minimall.api.dto.CatalogDtos.ProductSummaryResponse;
import com.minimall.api.dto.OrderDtos.OrderResponse;
import com.minimall.api.dto.OrderDtos.UpdateOrderStatusRequest;
import com.minimall.api.dto.UserDtos.AdminCreateUserRequest;
import com.minimall.api.dto.UserDtos.AdminUpdateUserStatusRequest;
import com.minimall.api.dto.UserDtos.UserResponse;
import com.minimall.api.service.CategoryService;
import com.minimall.api.service.OrderService;
import com.minimall.api.service.ProductService;
import com.minimall.api.service.UserAdminService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
  private final ProductService productService;
  private final CategoryService categoryService;
  private final OrderService orderService;
  private final UserAdminService userAdminService;

  public AdminController(ProductService productService, CategoryService categoryService, OrderService orderService, UserAdminService userAdminService) {
    this.productService = productService;
    this.categoryService = categoryService;
    this.orderService = orderService;
    this.userAdminService = userAdminService;
  }

  @GetMapping("/products")
  public List<ProductSummaryResponse> products(@RequestParam(required = false) String q, @RequestParam(required = false) Long categoryId, @RequestParam(required = false) String sort) {
    return productService.search(q, categoryId, sort, true);
  }

  @PostMapping("/products")
  public ProductDetailResponse createProduct(@Valid @RequestBody AdminProductRequest request) {
    return productService.create(request);
  }

  @PutMapping("/products/{id}")
  public ProductDetailResponse updateProduct(@PathVariable Long id, @Valid @RequestBody AdminProductRequest request) {
    return productService.update(id, request);
  }

  @DeleteMapping("/products/{id}")
  public void deleteProduct(@PathVariable Long id) {
    productService.delete(id);
  }

  @PutMapping("/products/{id}/status")
  public ProductDetailResponse updateProductStatus(@PathVariable Long id, @Valid @RequestBody ProductStatusRequest request) {
    return productService.updateStatus(id, request.status());
  }

  @GetMapping("/categories")
  public List<CategoryResponse> categories() {
    return categoryService.list();
  }

  @PostMapping("/categories")
  public CategoryResponse createCategory(@Valid @RequestBody AdminCategoryRequest request) {
    return categoryService.create(request);
  }

  @PutMapping("/categories/{id}")
  public CategoryResponse updateCategory(@PathVariable Long id, @Valid @RequestBody AdminCategoryRequest request) {
    return categoryService.update(id, request);
  }

  @DeleteMapping("/categories/{id}")
  public void deleteCategory(@PathVariable Long id) {
    categoryService.delete(id);
  }

  @GetMapping("/orders")
  public List<OrderResponse> orders() {
    return orderService.listAdmin();
  }

  @GetMapping("/orders/{id}")
  public OrderResponse order(@PathVariable Long id) {
    return orderService.adminDetail(id);
  }

  @PutMapping("/orders/{id}/status")
  public OrderResponse updateOrderStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
    return orderService.updateStatus(id, request.status());
  }

  @GetMapping("/users")
  public List<UserResponse> users() {
    return userAdminService.list();
  }

  @PostMapping("/users")
  public UserResponse createUser(@Valid @RequestBody AdminCreateUserRequest request) {
    return userAdminService.create(request);
  }

  @PutMapping("/users/{id}/status")
  public UserResponse updateUserStatus(@PathVariable Long id, @Valid @RequestBody AdminUpdateUserStatusRequest request) {
    return userAdminService.updateStatus(id, request.status());
  }
}

