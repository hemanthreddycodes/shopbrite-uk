package com.shopbrite.controller;

import com.shopbrite.dto.OrderDetailResponse;
import com.shopbrite.dto.OrderSummaryResponse;
import com.shopbrite.dto.UpdateOrderStatusRequest;
import com.shopbrite.enums.OrderStatus;
import com.shopbrite.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // GET /api/admin/orders
    // GET /api/admin/orders?status=PENDING
    // Get all orders — optionally filtered by status
    @GetMapping
    public ResponseEntity<List<OrderSummaryResponse>> getAllOrders(
            @RequestParam(required = false) OrderStatus status) {

        return ResponseEntity.ok(orderService.getAllOrders(status));
    }

    // PATCH /api/admin/orders/{orderId}/status
    // Update the status of a specific order
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderDetailResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(orderId, request));
    }
}