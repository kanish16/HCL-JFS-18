package com.example.membersapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Library member representation returned by the API")
public record MemberResponse(
        @Schema(description = "Member identifier", example = "42")
        Long id,
        @Schema(description = "Member's full name", example = "Alex Morgan")
        String fullName,
        @Schema(description = "Unique email address", example = "alex@example.com")
        String email,
        @Schema(description = "Contact phone number", example = "+1-555-0100")
        String phone,
        @Schema(description = "Membership plan", example = "PREMIUM")
        String membershipType,
        @Schema(description = "Whether the membership is active", example = "true")
        boolean active,
        @Schema(description = "Timestamp when the member joined", example = "2026-01-15T10:30:00")
        LocalDateTime joinedAt
) {
}
