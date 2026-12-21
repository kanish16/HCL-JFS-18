package com.example.jwtsecurity.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
