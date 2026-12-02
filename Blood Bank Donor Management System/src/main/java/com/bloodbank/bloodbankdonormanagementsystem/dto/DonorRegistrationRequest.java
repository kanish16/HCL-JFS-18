package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.util.Objects;

public record DonorRegistrationRequest(
        String fullName,
        int age,
        double weightKg,
        String bloodGroup,
        String phone
) {
    public DonorRegistrationRequest {
        Objects.requireNonNull(fullName, "Full name cannot be null");
        Objects.requireNonNull(bloodGroup, "Blood group cannot be null");
        Objects.requireNonNull(phone, "Phone cannot be null");
        fullName = fullName.trim();
        bloodGroup = bloodGroup.trim().toUpperCase();
        phone = phone.trim();
    }
}