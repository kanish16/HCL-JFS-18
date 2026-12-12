package com.bloodbank.bloodbankdonormanagementsystem.dto;

import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;

import java.time.LocalDate;

public record DonorEligibilityDto(
        String donorId,
        String fullName,
        String bloodGroup,
        String maskedPhone,
        boolean eligibleNow,
        LocalDate nextEligibleDate,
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