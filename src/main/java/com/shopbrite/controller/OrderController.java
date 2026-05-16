package com.shopbrite.controller;

import com.shopbrite.dto.OrderDetailResponse;
import com.shopbrite.dto.OrderSummaryResponse;
import com.shopbrite.repository.UserRepository;
import com.shopbrite.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public OrderController(OrderService orderService,
                           UserRepository userRepository) {
        this.orderService   = orderService;
        this.userRepository = userRepository;
    }

    // POST /api/orders
    // Place an order from the current cart
    @PostMapping
    public ResponseEntity<OrderDetailResponse> placeOrder(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        OrderDetailResponse response = orderService.placeOrder(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/orders
    // Get all orders for the logged in user
    @GetMapping
    public ResponseEntity<List<OrderSummaryResponse>> getUserOrders(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }

    // GET /api/orders/{orderId}
    // Get full detail of one specific order
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailResponse> getOrderById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId) {

        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(orderService.getOrderById(userId, orderId));
    }

    // Private helper — get userId from JWT token
    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }
}