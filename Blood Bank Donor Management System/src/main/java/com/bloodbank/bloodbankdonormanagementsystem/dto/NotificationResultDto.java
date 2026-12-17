package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.time.Instant;
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */

public record NotificationResultDto(
        String correlationId,
        String donorId,
        String maskedPhone,
        boolean success,
        String statusDetail,
        Instant processedAtUtc
) {
    public static String maskPhone(String rawPhone) {
        if (rawPhone == null || rawPhone.length() < 4) {
            return "****";
        }
        return "******" + rawPhone.substring(rawPhone.length() - 4);
    }
}