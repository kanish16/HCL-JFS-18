package com.bloodbank.bloodbankdonormanagementsystem.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

// [CONCEPT: Strict DTO Separation & Validation] This API-only request DTO uses Jakarta validation and OpenAPI metadata.
@Schema(description = "Request payload to register a new blood donor and evaluate immediate eligibility")
public record DonorRegistrationRequest(
        @Schema(description = "Donor's full legal name", example = "Karthik Subramanian")
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
        String fullName,

        @Schema(description = "Donor age in years (must be 18–65)", example = "26", minimum = "18", maximum = "65")
        @NotNull(message = "Age is required")
        @Min(value = 18, message = "Donor must be at least 18 years old")
        @Max(value = 65, message = "Donor age cannot exceed 65 years")
        Integer age,

        @Schema(description = "Donor weight in kilograms (minimum 50.0 kg)", example = "68.5", minimum = "50.0")
        @NotNull(message = "Weight in kg is required")
        @DecimalMin(value = "50.0", message = "Donor weight must be at least 50.0 kg")
        Double weightKg,

        @Schema(description = "ABO/Rh blood group", example = "O+", allowableValues = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"})
        @NotBlank(message = "Blood group is required")
        @Pattern(regexp = "^(A|B|AB|O)[+-]$", message = "Blood group must be one of A+, A-, B+, B-, AB+, AB-, O+, O-")
        String bloodGroup,

        @Schema(description = "10-digit mobile number (stored securely, masked in responses)", example = "9876543210")
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        String phone
) {
    public DonorRegistrationRequest {
        if (fullName != null) fullName = fullName.trim();
        if (bloodGroup != null) bloodGroup = bloodGroup.trim().toUpperCase();
        if (phone != null) phone = phone.trim();
    }
}