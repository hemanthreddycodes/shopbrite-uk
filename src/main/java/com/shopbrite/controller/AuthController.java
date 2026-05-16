package com.shopbrite.controller;

import com.shopbrite.dto.AuthResponse;
import com.shopbrite.dto.LoginRequest;
import com.shopbrite.dto.RegisterRequest;
import com.shopbrite.dto.UserResponse;
import com.shopbrite.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/register
    // @Valid triggers the validation annotations on RegisterRequest
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {

        UserResponse response = authService.register(request);

        // Return 201 Created — not 200 OK
        // 201 means a new resource was successfully created
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}