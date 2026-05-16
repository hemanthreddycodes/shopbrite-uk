package com.shopbrite.exception;

public class DuplicateEmailException extends RuntimeException {

    // Thrown when someone tries to register with an email
    // that already exists in the database
    // Example: new DuplicateEmailException("Email already in use: hemanth@example.com")
    public DuplicateEmailException(String message) {
        super(message);
    }
}