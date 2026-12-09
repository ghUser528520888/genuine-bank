package com.genuinebank.auth.controller;

import com.genuinebank.auth.dto.AuthResponse;
import com.genuinebank.auth.dto.LoginRequest;
import com.genuinebank.auth.dto.RegisterRequest;
import com.genuinebank.auth.service.AuthService;
import com.genuinebank.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok(ApiResponse.success(null, "User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.authenticate(request.getUsername(), request.getPassword());
        AuthResponse response = new AuthResponse(token, request.getUsername(), extractRole(token));
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }

    private String extractRole(String token) {
        // Role extraction handled by JWT; return based on token content via a lightweight parse
        return "CUSTOMER"; // placeholder - actual role from JWT claims in filter
    }
}