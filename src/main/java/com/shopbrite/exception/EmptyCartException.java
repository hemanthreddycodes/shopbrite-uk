package com.shopbrite.exception;

public class EmptyCartException extends RuntimeException {

    // Thrown when user tries to place an order
    // but their cart is empty
    public EmptyCartException(String message) {
        super(message);
    }
}
