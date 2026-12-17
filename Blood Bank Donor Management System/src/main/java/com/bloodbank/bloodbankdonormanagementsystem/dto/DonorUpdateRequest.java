package com.bloodbank.bloodbankdonormanagementsystem.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */

public record DonorUpdateRequest(
        @DecimalMin(value = "50.0", message = "Donor weight must be at least 50.0 kg")
        Double weightKg,

        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        String phone
) {
    public DonorUpdateRequest {
        if (phone != null) {
            phone = phone.trim();
        }
    }
}