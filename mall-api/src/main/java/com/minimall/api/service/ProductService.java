package com.minimall.api.service;

import com.minimall.api.common.ApiException;
import com.minimall.api.domain.Product;
import com.minimall.api.domain.ProductSku;
import com.minimall.api.domain.ProductStatus;
import com.minimall.api.dto.CatalogDtos.AdminProductRequest;
import com.minimall.api.dto.CatalogDtos.ProductDetailResponse;
import com.minimall.api.dto.CatalogDtos.ProductSummaryResponse;
import com.minimall.api.repository.CategoryRepository;
import com.minimall.api.repository.ProductRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final CatalogMapper mapper;
  private final EventPublisher eventPublisher;
  private final SearchIndexService searchIndexService;

  public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, CatalogMapper mapper, EventPublisher eventPublisher, SearchIndexService searchIndexService) {
    this.productRepository = productRepository;
    this.categoryRepository = categoryRepository;
    this.mapper = mapper;
    this.eventPublisher = eventPublisher;
    this.searchIndexService = searchIndexService;
  }

  @Transactional(readOnly = true)
  public List<ProductSummaryResponse> search(String q, Long categoryId, String sort, boolean admin) {
    ProductStatus status = admin ? null : ProductStatus.ACTIVE;
    Comparator<ProductSummaryResponse> comparator = switch (sort == null ? "newest" : sort) {
      case "price-asc" -> Comparator.comparing(ProductSummaryResponse::minPriceCents);
      case "price-desc" -> Comparator.comparing(ProductSummaryResponse::minPriceCents).reversed();
      case "sales" -> Comparator.comparing(ProductSummaryResponse::sales).reversed();
      default -> Comparator.comparing(ProductSummaryResponse::id).reversed();
    };
    return productRepository.search(blankToNull(q), categoryId, status).stream()
      .map(mapper::productSummary)
      .sorted(comparator)
      .toList();
  }

  @Transactional(readOnly = true)
  public ProductDetailResponse detail(Long id, boolean admin) {
    Product product = requireProduct(id);
    if (!admin && product.getStatus() != ProductStatus.ACTIVE) {
      throw new ApiException(HttpStatus.NOT_FOUND, "Product not found");
    }
    return mapper.productDetail(product);
  }

  @Transactional
  public ProductDetailResponse create(AdminProductRequest request) {
    Product product = new Product();
    apply(product, request);
    ProductSku sku = new ProductSku();
    sku.setProduct(product);
    sku.setSkuName(request.skuName());
    sku.setPriceCents(request.priceCents());
    sku.setStock(request.stock());
    product.getSkus().add(sku);
    productRepository.save(product);
    searchIndexService.indexProduct(product);
    eventPublisher.publishProductSync(product.getId());
    return mapper.productDetail(product);
  }

  @Transactional
  public ProductDetailResponse update(Long id, AdminProductRequest request) {
    Product product = requireProduct(id);
    apply(product, request);
    ProductSku sku = product.getSkus().stream().findFirst().orElseGet(() -> {
      ProductSku created = new ProductSku();
      created.setProduct(product);
      product.getSkus().add(created);
      return created;
    });
    sku.setSkuName(request.skuName());
    sku.setPriceCents(request.priceCents());
    sku.setStock(request.stock());
    productRepository.save(product);
    searchIndexService.indexProduct(product);
    eventPublisher.publishProductSync(product.getId());
    return mapper.productDetail(product);
  }

  @Transactional
  public void delete(Long id) {
    productRepository.delete(requireProduct(id));
  }

  @Transactional
  public ProductDetailResponse updateStatus(Long id, ProductStatus status) {
    Product product = requireProduct(id);
    product.setStatus(status);
    productRepository.save(product);
    eventPublisher.publishProductSync(product.getId());
    return mapper.productDetail(product);
  }

  private void apply(Product product, AdminProductRequest request) {
    product.setCategory(categoryRepository.findById(request.categoryId())
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found")));
    product.setName(request.name());
    product.setSlug(request.slug());
    product.setSubtitle(request.subtitle());
    product.setDescription(request.description());
    product.setCoverUrl(request.coverUrl());
    product.setStatus(request.status());
  }

  private Product requireProduct(Long id) {
    return productRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
  }

  private String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}

