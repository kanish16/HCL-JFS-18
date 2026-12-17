package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.time.LocalDate;
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */

public record DonorEligibilityDetailDto(
        String donorId,
        String bloodGroup,
        boolean eligibleNow,
        LocalDate lastDonationDate,
        LocalDate nextEligibleDate,
        long remainingCooldownDays
) {
}