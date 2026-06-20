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
import java.time.Instant;

@Entity
@Table(name = "inventory_logs")
public class InventoryLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "sku_id", nullable = false)
  private ProductSku sku;

  @Column(name = "change_quantity", nullable = false)
  private Integer changeQuantity;

  @Column(nullable = false)
  private String reason;

  @Column(name = "ref_no", nullable = false)
  private String refNo;

  @Column(name = "created_at", insertable = false, updatable = false)
  private Instant createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public ProductSku getSku() { return sku; }
  public void setSku(ProductSku sku) { this.sku = sku; }
  public Integer getChangeQuantity() { return changeQuantity; }
  public void setChangeQuantity(Integer changeQuantity) { this.changeQuantity = changeQuantity; }
  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }
  public String getRefNo() { return refNo; }
  public void setRefNo(String refNo) { this.refNo = refNo; }
  public Instant getCreatedAt() { return createdAt; }
}

