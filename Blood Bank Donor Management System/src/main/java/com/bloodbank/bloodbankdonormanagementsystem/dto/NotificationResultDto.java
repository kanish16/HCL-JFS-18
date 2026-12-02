package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.time.Instant;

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