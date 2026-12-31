package com.example.booksapi.controller;

import com.example.booksapi.dto.AuthResponse;
import com.example.booksapi.dto.LoginRequest;
import com.example.booksapi.dto.RefreshRequest;
import com.example.booksapi.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "JWT login, refresh, and logout endpoints")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        logger.info("HTTP POST /api/v1/auth/login completed status=200 outcome=success");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        AuthResponse response = authService.refresh(request);
        logger.info("HTTP POST /api/v1/auth/refresh completed status=200 outcome=success");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request);
        logger.info("HTTP POST /api/v1/auth/logout completed status=204 outcome=success");
        return ResponseEntity.noContent().build();
    }
}