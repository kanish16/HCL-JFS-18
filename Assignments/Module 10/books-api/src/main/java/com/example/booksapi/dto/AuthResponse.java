// AuthResponse.java
package com.example.booksapi.dto;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long expiresInSeconds,
        String refreshToken
) {}