package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.math.BigDecimal;
import java.time.Instant;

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