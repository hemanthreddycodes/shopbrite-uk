package com.shopbrite.service;

import com.shopbrite.dto.OrderDetailResponse;
import com.shopbrite.dto.OrderItemResponse;
import com.shopbrite.dto.OrderSummaryResponse;
import com.shopbrite.dto.UpdateOrderStatusRequest;
import com.shopbrite.enums.OrderStatus;
import com.shopbrite.exception.EmptyCartException;
import com.shopbrite.exception.OrderNotFoundException;
import com.shopbrite.model.*;
import com.shopbrite.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;

    // VAT rate — 20% as per UK law
    private static final BigDecimal VAT_RATE = new BigDecimal("0.20");

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            CartRepository cartRepository) {
        this.orderRepository     = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository      = cartRepository;
    }

    // Convert cart to order
    // This is the most important method in Slice 7
    @Override
    @Transactional
    public OrderDetailResponse placeOrder(Long userId) {

        // Step 1 — Find the user's cart
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EmptyCartException(
                        "Cannot place order — cart is empty"
                ));

        // Step 2 — Check cart is not empty
        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException(
                    "Cannot place order — cart is empty"
            );
        }

        // Step 3 — Calculate totals from cart items
        BigDecimal subtotal = cart.getItems().stream()
                .map(item -> item.getProduct().getPrice()
                        .multiply(new BigDecimal(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal vatAmount = subtotal
                .multiply(VAT_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalAmount = subtotal.add(vatAmount);

        // Step 4 — Create the Order
        // @PrePersist sets orderDate and status = PENDING automatically
        Order order = new Order();
        order.setUser(cart.getUser());
        order.setSubtotal(subtotal);
        order.setVatAmount(vatAmount);
        order.setTotalAmount(totalAmount);

        // Save order first to get the ID
        Order savedOrder = orderRepository.save(order);

        // Step 5 — Convert each CartItem to OrderItem
        // Store PRICE SNAPSHOT — price at time of order
        List<OrderItem> orderItems = cart.getItems().stream()
                .map(cartItem -> {
                    BigDecimal unitPrice = cartItem.getProduct().getPrice();
                    BigDecimal lineTotal = unitPrice
                            .multiply(new BigDecimal(cartItem.getQuantity()))
                            .setScale(2, RoundingMode.HALF_UP);

                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrder(savedOrder);
                    orderItem.setProduct(cartItem.getProduct());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setUnitPrice(unitPrice);   // SNAPSHOT
                    orderItem.setLineTotal(lineTotal);   // SNAPSHOT
                    return orderItem;
                })
                .collect(Collectors.toList());

        // Save all order items
        orderItemRepository.saveAll(orderItems);
        savedOrder.setItems(orderItems);

        // Step 6 — Clear the cart after order placed
        cart.getItems().clear();
        cartRepository.save(cart);

        // Step 7 — Build and return OrderDetailResponse
        return buildOrderDetailResponse(savedOrder);
    }

    // Get all orders for a user — used in Slice 8
    @Override
    public List<OrderSummaryResponse> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(order -> new OrderSummaryResponse(
                        order.getId(),
                        order.getOrderDate(),
                        order.getStatus(),
                        order.getTotalAmount()
                ))
                .collect(Collectors.toList());
    }

    // Get full detail of one specific order
    @Override
    public OrderDetailResponse getOrderById(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + orderId
                ));
        return buildOrderDetailResponse(order);
    }

    // ── Private helper methods ──────────────────────

    // Build full OrderDetailResponse from Order entity
    private OrderDetailResponse buildOrderDetailResponse(Order order) {

        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getLineTotal()
                ))
                .collect(Collectors.toList());

        return new OrderDetailResponse(
                order.getId(),
                order.getOrderDate(),
                order.getStatus(),
                itemResponses,
                order.getSubtotal(),
                order.getVatAmount(),
                order.getTotalAmount()
        );
    }


    // Admin — Get all orders across all users
// Optionally filter by status
    @Override
    public List<OrderSummaryResponse> getAllOrders(OrderStatus status) {

        List<Order> orders;

        if (status != null) {
            // Filter by status if provided
            orders = orderRepository.findByStatus(status);
        } else {
            // Return all orders
            orders = orderRepository.findAll();
        }

        return orders.stream()
                .map(order -> new OrderSummaryResponse(
                        order.getId(),
                        order.getOrderDate(),
                        order.getStatus(),
                        order.getTotalAmount()
                ))
                .collect(Collectors.toList());
    }

    // Admin — Update the status of an order
    @Override
    @Transactional
    public OrderDetailResponse updateOrderStatus(Long orderId,
                                                 UpdateOrderStatusRequest request) {

        // Find the order — throw 404 if not found
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + orderId
                ));

        // Update the status
        order.setStatus(request.getStatus());
        Order updatedOrder = orderRepository.save(order);

        return buildOrderDetailResponse(updatedOrder);
    }
}