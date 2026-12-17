package com.bloodbank.bloodbankdonormanagementsystem.dto;

import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Donor profile summary with masked PII and current donation eligibility status")
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */
public record DonorEligibilityDto(
        @Schema(description = "Unique donor identifier", example = "DNR-1003")
        String donorId,

        @Schema(description = "Donor full name", example = "Karthik Subramanian")
        String fullName,

        @Schema(description = "ABO/Rh blood group", example = "O+")
        String bloodGroup,

        @Schema(description = "Privacy-masked phone number (NFR-11)", example = "******3210")
        String maskedPhone,

        @Schema(description = "True if donor passes age, weight, and 90-day cooldown rules today", example = "true")
        boolean eligibleNow,

        @Schema(description = "Earliest UTC date the donor is eligible to donate", example = "2026-12-16")
        LocalDate nextEligibleDate,

        @Schema(description = "Active Spring persistence profile mode", example = "IN_MEMORY")
        String persistenceMode
) {
    public static DonorEligibilityDto fromDonor(
            Donor donor,
            boolean eligibleNow,
            LocalDate nextEligibleDate,
            String persistenceMode) {
        return new DonorEligibilityDto(
                donor.getDonorId(),
                donor.getName(),
                donor.getBloodGroup(),
                NotificationResultDto.maskPhone(donor.getPhone()),
                eligibleNow,
                nextEligibleDate,
                persistenceMode
        );
    }
}