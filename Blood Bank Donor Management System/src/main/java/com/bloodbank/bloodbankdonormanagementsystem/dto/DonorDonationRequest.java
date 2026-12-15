package com.bloodbank.bloodbankdonormanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DonorDonationRequest(
        @NotBlank(message = "Component type is required")
        @Pattern(
                regexp = "^(WHOLE_BLOOD|PRBC|PLATELETS|FFP)$",
                message = "Component type must be WHOLE_BLOOD, PRBC, PLATELETS, or FFP"
        )
        String componentType
) {
    public DonorDonationRequest {
        if (componentType != null) {
            componentType = componentType.trim().toUpperCase();
        }
    }
}