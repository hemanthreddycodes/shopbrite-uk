package com.shopbrite.service;

import com.shopbrite.dto.AuthResponse;
import com.shopbrite.dto.LoginRequest;
import com.shopbrite.dto.RegisterRequest;
import com.shopbrite.dto.UserResponse;

public interface AuthService {

    // Register a new user and return their details
    UserResponse register(RegisterRequest request);
    //Login
    AuthResponse login(LoginRequest request);
}