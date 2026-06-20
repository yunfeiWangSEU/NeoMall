package com.minimall.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
public class OrderItem {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private CustomerOrder order;

  @Column(name = "product_id", nullable = false)
  private Long productId;

  @Column(name = "sku_id", nullable = false)
  private Long skuId;

  @Column(name = "product_name", nullable = false)
  private String productName;

  @Column(name = "sku_name", nullable = false)
  private String skuName;

  @Column(name = "image_url", nullable = false)
  private String imageUrl;

  @Column(name = "unit_price_cents", nullable = false)
  private Long unitPriceCents;

  @Column(nullable = false)
  private Integer quantity;

  @Column(name = "subtotal_cents", nullable = false)
  private Long subtotalCents;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public CustomerOrder getOrder() { return order; }
  public void setOrder(CustomerOrder order) { this.order = order; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
  public Long getSkuId() { return skuId; }
  public void setSkuId(Long skuId) { this.skuId = skuId; }
  public String getProductName() { return productName; }
  public void setProductName(String productName) { this.productName = productName; }
  public String getSkuName() { return skuName; }
  public void setSkuName(String skuName) { this.skuName = skuName; }
  public String getImageUrl() { return imageUrl; }
  public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
  public Long getUnitPriceCents() { return unitPriceCents; }
  public void setUnitPriceCents(Long unitPriceCents) { this.unitPriceCents = unitPriceCents; }
  public Integer getQuantity() { return quantity; }
  public void setQuantity(Integer quantity) { this.quantity = quantity; }
  public Long getSubtotalCents() { return subtotalCents; }
  public void setSubtotalCents(Long subtotalCents) { this.subtotalCents = subtotalCents; }
}

