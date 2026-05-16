package com.shopbrite.exception;

public class InvalidCredentialsException extends  RuntimeException {

    // Thrown when email or password is wrong during login
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
