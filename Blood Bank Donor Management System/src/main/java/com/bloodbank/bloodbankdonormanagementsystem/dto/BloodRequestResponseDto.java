package com.bloodbank.bloodbankdonormanagementsystem.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Hospital blood request details")
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */
public record BloodRequestResponseDto(
        String requestId,
        String hospitalName,
        String bloodGroup,
        String componentType,
        int unitsRequired,
        String urgency,
        String status,
        Long version,
        Instant createdAtUtc
) {}
