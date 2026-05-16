package com.shopbrite.exception;

public class ProductNotFoundException extends RuntimeException {

    // When we throw this exception, we pass a message explaining what went wrong
    // Example: "Product not found with id: 5"
    public ProductNotFoundException(String message) {
        super(message);
    }
}