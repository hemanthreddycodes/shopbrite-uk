package com.shopbrite.exception;

public class CartItemNotFoundException extends RuntimeException {

    // Thrown when a cart item is not found
    // or doesn't belong to the current user's cart
    public CartItemNotFoundException(String message) {
        super(message);
    }
}