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
@Table(name = "payments")
public class Payment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private CustomerOrder order;

  @Column(name = "payment_no", nullable = false, unique = true)
  private String paymentNo;

  @Column(nullable = false)
  private String channel;

  @Column(name = "amount_cents", nullable = false)
  private Long amountCents;

  @Column(nullable = false)
  private String status;

  @Column(name = "paid_at")
  private Instant paidAt;

  @Column(name = "created_at", insertable = false, updatable = false)
  private Instant createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public CustomerOrder getOrder() { return order; }
  public void setOrder(CustomerOrder order) { this.order = order; }
  public String getPaymentNo() { return paymentNo; }
  public void setPaymentNo(String paymentNo) { this.paymentNo = paymentNo; }
  public String getChannel() { return channel; }
  public void setChannel(String channel) { this.channel = channel; }
  public Long getAmountCents() { return amountCents; }
  public void setAmountCents(Long amountCents) { this.amountCents = amountCents; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public Instant getPaidAt() { return paidAt; }
  public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
  public Instant getCreatedAt() { return createdAt; }
}

