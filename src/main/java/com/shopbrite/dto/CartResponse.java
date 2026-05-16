package com.shopbrite.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartResponse {

    private List<CartItemResponse> items;
    private BigDecimal subtotal;    // total before VAT
    private BigDecimal vatAmount;   // 20% of subtotal
    private BigDecimal totalAmount; // subtotal + VAT

    // Default constructor
    public CartResponse() {}

    // Full constructor
    public CartResponse(List<CartItemResponse> items,
                        BigDecimal subtotal,
                        BigDecimal vatAmount,
                        BigDecimal totalAmount) {
        this.items       = items;
        this.subtotal    = subtotal;
        this.vatAmount   = vatAmount;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public List<CartItemResponse> getItems() { return items; }
    public void setItems(List<CartItemResponse> items) { this.items = items; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getVatAmount() { return vatAmount; }
    public void setVatAmount(BigDecimal vatAmount) { this.vatAmount = vatAmount; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}