package com.bloodbank.bloodbankdonormanagementsystem.dto;

import jakarta.validation.constraints.*;

public record DonorRegistrationRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
        String fullName,

        @NotNull(message = "Age is required")
        @Min(value = 18, message = "Donor must be at least 18 years old")
        @Max(value = 65, message = "Donor age cannot exceed 65 years")
        Integer age,

        @NotNull(message = "Weight in kg is required")
        @DecimalMin(value = "50.0", message = "Donor weight must be at least 50.0 kg")
        Double weightKg,

        @NotBlank(message = "Blood group is required")
        @Pattern(regexp = "^(A|B|AB|O)[+-]$", message = "Blood group must be one of A+, A-, B+, B-, AB+, AB-, O+, O-")
        String bloodGroup,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        String phone
) {
    public DonorRegistrationRequest {
        if (fullName != null) {
            fullName = fullName.trim();
        }
        if (bloodGroup != null) {
            bloodGroup = bloodGroup.trim().toUpperCase();
        }
        if (phone != null) {
            phone = phone.trim();
        }
    }
}