package com.shopbrite.repository;

import com.shopbrite.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    // Find a cart by the user's ID
    // Each user has exactly one cart
    Optional<Cart> findByUserId(Long userId);
}
