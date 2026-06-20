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
@Table(name = "product_skus")
public class ProductSku {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  @Column(name = "sku_name", nullable = false)
  private String skuName;

  @Column(name = "price_cents", nullable = false)
  private Long priceCents;

  @Column(nullable = false)
  private Integer stock;

  @Column(name = "locked_stock", nullable = false)
  private Integer lockedStock = 0;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Product getProduct() { return product; }
  public void setProduct(Product product) { this.product = product; }
  public String getSkuName() { return skuName; }
  public void setSkuName(String skuName) { this.skuName = skuName; }
  public Long getPriceCents() { return priceCents; }
  public void setPriceCents(Long priceCents) { this.priceCents = priceCents; }
  public Integer getStock() { return stock; }
  public void setStock(Integer stock) { this.stock = stock; }
  public Integer getLockedStock() { return lockedStock; }
  public void setLockedStock(Integer lockedStock) { this.lockedStock = lockedStock; }
  public int availableStock() { return stock - lockedStock; }
}

