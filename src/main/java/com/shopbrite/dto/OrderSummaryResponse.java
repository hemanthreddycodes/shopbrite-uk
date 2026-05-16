package com.shopbrite.dto;

import com.shopbrite.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderSummaryResponse {

    private Long orderId;
    private LocalDateTime orderDate;
    private OrderStatus status;
    private BigDecimal totalAmount;

    // Default constructor
    public OrderSummaryResponse() {}

    // Full constructor
    public OrderSummaryResponse(Long orderId, LocalDateTime orderDate,
                                OrderStatus status, BigDecimal totalAmount) {
        this.orderId     = orderId;
        this.orderDate   = orderDate;
        this.status      = status;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}