package com.shopbrite.service;

import com.shopbrite.dto.AddToCartRequest;
import com.shopbrite.dto.CartResponse;
import com.shopbrite.dto.UpdateCartItemRequest;

public interface CartService {

    // Get the current user's cart
    CartResponse getCart(Long userId);

    // Add a product to the cart
    CartResponse addItem(Long userId, AddToCartRequest request);

    // Update quantity of a cart item
    CartResponse updateItem(Long userId, Long cartItemId,
                            UpdateCartItemRequest request);

    // Remove a single item from the cart
    void removeItem(Long userId, Long cartItemId);
}