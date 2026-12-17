package com.bloodbank.bloodbankdonormanagementsystem.dto;

import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import java.time.LocalDate;
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */

public record BloodUnitSummaryDto(
        String barcode,
        String bloodGroup,
        String componentType,
        LocalDate collectionDate,
        LocalDate expiryDate,
        String statusLabel
) {
    public static BloodUnitSummaryDto fromEntity(BloodUnit unit) {
        return new BloodUnitSummaryDto(
                unit.getBarcode(),
                unit.getBloodGroup(),
                unit.getComponentType(),
                unit.getCollectionDate(),
                unit.getExpiryDate(),
                unit.getStatus().displayLabel()
        );
    }
}