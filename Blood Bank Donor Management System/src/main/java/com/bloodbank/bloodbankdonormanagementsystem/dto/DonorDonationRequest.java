package com.bloodbank.bloodbankdonormanagementsystem.dto;

import com.bloodbank.bloodbankdonormanagementsystem.validation.ValidBloodComponent;
import jakarta.validation.constraints.NotBlank;

public record DonorDonationRequest(
        @NotBlank(message = "Component type is required")
        @ValidBloodComponent(allowWholeBlood = true)
        String componentType
) {
    public DonorDonationRequest {
        if (componentType != null) {
            componentType = componentType.trim().toUpperCase();
        }
    }
}