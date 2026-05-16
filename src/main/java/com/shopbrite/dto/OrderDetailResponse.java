package com.shopbrite.dto;

import com.shopbrite.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDetailResponse {

    private Long orderId;
    private LocalDateTime orderDate;
    private OrderStatus status;
    private List<OrderItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal vatAmount;
    private BigDecimal totalAmount;

    // Default constructor
    public OrderDetailResponse() {}

    // Full constructor
    public OrderDetailResponse(Long orderId, LocalDateTime orderDate,
                               OrderStatus status, List<OrderItemResponse> items,
                               BigDecimal subtotal, BigDecimal vatAmount,
                               BigDecimal totalAmount) {
        this.orderId     = orderId;
        this.orderDate   = orderDate;
        this.status      = status;
        this.items       = items;
        this.subtotal    = subtotal;
        this.vatAmount   = vatAmount;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public List<OrderItemResponse> getItems() { return items; }
    public void setItems(List<OrderItemResponse> items) { this.items = items; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getVatAmount() { return vatAmount; }
    public void setVatAmount(BigDecimal vatAmount) { this.vatAmount = vatAmount; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}