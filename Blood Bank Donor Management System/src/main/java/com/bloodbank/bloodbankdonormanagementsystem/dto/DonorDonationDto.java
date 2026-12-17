package com.bloodbank.bloodbankdonormanagementsystem.dto;

import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.UnitStatus;

import java.time.LocalDate;
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */

public record DonorDonationDto(
        String unitBarcode,
        String donorId,
        String bloodGroup,
        String componentType,
        LocalDate collectionDate,
        LocalDate expiryDate,
        String status
) {
    public static DonorDonationDto fromBloodUnit(BloodUnit unit) {
        String normalizedStatus = switch (unit.getStatus()) {
            case UnitStatus.Available a -> "AVAILABLE";
            case UnitStatus.Reserved r -> "RESERVED";
            case UnitStatus.Issued i -> "ISSUED";
            case UnitStatus.Expired e -> "EXPIRED";
            case UnitStatus.Discarded d -> "DISCARDED";
        };

        return new DonorDonationDto(
                unit.getBarcode(),
                unit.getDonorId(),
                unit.getBloodGroup(),
                unit.getComponentType(),
                unit.getCollectionDate(),
                unit.getExpiryDate(),
                normalizedStatus
        );
    }
}