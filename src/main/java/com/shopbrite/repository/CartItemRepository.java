package com.shopbrite.repository;

import com.shopbrite.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // Find a cart item by its ID and the cart it belongs to
    // This ensures a user can only modify items in THEIR cart
    Optional<CartItem> findByIdAndCartId(Long id, Long cartId);

    // Find a cart item by product ID and cart ID
    // Used to check if product is already in the cart
    Optional<CartItem> findByProductIdAndCartId(Long productId, Long cartId);
}