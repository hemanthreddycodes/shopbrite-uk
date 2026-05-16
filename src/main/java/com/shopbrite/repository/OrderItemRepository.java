package com.shopbrite.repository;

import com.shopbrite.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // No custom methods needed
    // JpaRepository gives us save() which is all we need
}