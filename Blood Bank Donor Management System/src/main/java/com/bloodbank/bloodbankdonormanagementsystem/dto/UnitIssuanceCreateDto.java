package com.bloodbank.bloodbankdonormanagementsystem.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
/**
 * Strict DTO separation: this request record exposes only requestId, unitBarcode, and fee; internal version stays hidden.
 */

public record UnitIssuanceCreateDto(
        @NotBlank(message = "Request ID is required")
        @Pattern(regexp = "^REQ-[0-9]{4,}$", message = "Request ID must match format REQ-XXXX")
        String requestId,

        @NotBlank(message = "Unit barcode is required")
        @Pattern(regexp = "^UNT-[0-9]{4,}$", message = "Unit barcode must match format UNT-XXXX")
        String unitBarcode,

        @NotNull(message = "Processing fee is required")
        @DecimalMin(value = "0.00", inclusive = true, message = "Processing fee cannot be negative")
        @Digits(integer = 8, fraction = 2, message = "Processing fee must have at most 2 decimal places")
        BigDecimal processingFee
) {
    public UnitIssuanceCreateDto {
        if (requestId != null) requestId = requestId.trim().toUpperCase();
        if (unitBarcode != null) unitBarcode = unitBarcode.trim().toUpperCase();
    }
}