package com.shopbrite.service;

import com.shopbrite.dto.OrderDetailResponse;
import com.shopbrite.dto.OrderSummaryResponse;
import com.shopbrite.dto.UpdateOrderStatusRequest;
import com.shopbrite.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    // Place an order from the current cart
    OrderDetailResponse placeOrder(Long userId);

    // Get all orders for a user
    List<OrderSummaryResponse> getUserOrders(Long userId);

    // Get full detail of one order
    OrderDetailResponse getOrderById(Long userId, Long orderId);

    //new admin methods
    List<OrderSummaryResponse> getAllOrders(OrderStatus status);
    OrderDetailResponse updateOrderStatus(Long orderId,
                                          UpdateOrderStatusRequest request);
}