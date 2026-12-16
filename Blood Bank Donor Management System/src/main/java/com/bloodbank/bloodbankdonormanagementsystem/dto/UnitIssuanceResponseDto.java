package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record UnitIssuanceResponseDto(
        String issuanceId,
        String requestId,
        String unitBarcode,
        String bloodGroup,
        String componentType,
        BigDecimal processingFee,
        Long unitVersion,
        Instant issuedAtUtc
) {
}