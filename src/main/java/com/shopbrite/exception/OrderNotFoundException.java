package com.shopbrite.exception;

public class OrderNotFoundException extends RuntimeException {

    // Thrown when an order is not found
    // or doesn't belong to the current user
    public OrderNotFoundException(String message) {
        super(message);
    }
}
