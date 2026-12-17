package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.time.Instant;
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */

public record PartnerStockResultDto(
        String bankName,
        int matchingUnits,
        boolean reachable,
        String statusNote,
        Instant checkedAtUtc
) {}