package com.minimall.api.controller;

import com.minimall.api.dto.CatalogDtos.CategoryResponse;
import com.minimall.api.dto.CatalogDtos.ProductDetailResponse;
import com.minimall.api.dto.CatalogDtos.ProductSummaryResponse;
import com.minimall.api.service.CategoryService;
import com.minimall.api.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogController {
  private final ProductService productService;
  private final CategoryService categoryService;

  public CatalogController(ProductService productService, CategoryService categoryService) {
    this.productService = productService;
    this.categoryService = categoryService;
  }

  @GetMapping("/products")
  public List<ProductSummaryResponse> products(
    @RequestParam(required = false) String q,
    @RequestParam(required = false) Long categoryId,
    @RequestParam(required = false) String sort
  ) {
    return productService.search(q, categoryId, sort, false);
  }

  @GetMapping("/products/{id}")
  public ProductDetailResponse product(@PathVariable Long id) {
    return productService.detail(id, false);
  }

  @GetMapping("/categories")
  public List<CategoryResponse> categories() {
    return categoryService.list();
  }
}

