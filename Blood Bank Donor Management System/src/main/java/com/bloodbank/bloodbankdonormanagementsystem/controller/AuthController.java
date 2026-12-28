package com.bloodbank.bloodbankdonormanagementsystem.controller;

import com.bloodbank.bloodbankdonormanagementsystem.dto.LoginRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.LogoutRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.RefreshRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.TokenResponse;
import com.bloodbank.bloodbankdonormanagementsystem.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("postgres")
@RequestMapping("/api/v1/auth")
@Tag(name = "0. Authentication", description = "JWT Login, Refresh Token Rotation, and Logout")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }
}