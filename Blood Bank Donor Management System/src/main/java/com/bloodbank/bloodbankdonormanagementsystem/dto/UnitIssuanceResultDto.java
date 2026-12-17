package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.math.BigDecimal;
import java.time.Instant;
/**
 * Strict DTO separation: records expose API-safe input/output fields instead of internal entities.
 */

public record UnitIssuanceResultDto(
        String issuanceId,
        String correlationId,
        String requestId,
        String unitBarcode,
        String hospitalName,
        BigDecimal processingFee,
        Instant issuedAtUtc,
        long unitVersion,
        long requestVersion
) {}