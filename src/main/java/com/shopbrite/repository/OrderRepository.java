package com.shopbrite.repository;

import com.shopbrite.enums.OrderStatus;
import com.shopbrite.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Get all orders for a specific user
    // Used in order history (Slice 8)
    List<Order> findByUserId(Long userId);

    // Get a specific order that belongs to a specific user
    // Security — user can only see their own orders
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    // Admin — find all orders with a specific status
    List<Order> findByStatus(OrderStatus status);
}