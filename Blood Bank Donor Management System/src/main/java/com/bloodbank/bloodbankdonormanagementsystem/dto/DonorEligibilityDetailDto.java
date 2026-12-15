package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.time.LocalDate;

public record DonorEligibilityDetailDto(
        String donorId,
        String bloodGroup,
        boolean eligibleNow,
        LocalDate lastDonationDate,
        LocalDate nextEligibleDate,
        long remainingCooldownDays
) {
}