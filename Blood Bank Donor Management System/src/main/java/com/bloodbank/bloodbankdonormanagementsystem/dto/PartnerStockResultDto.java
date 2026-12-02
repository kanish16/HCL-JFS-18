package com.bloodbank.bloodbankdonormanagementsystem.dto;

import java.time.Instant;

public record PartnerStockResultDto(
        String bankName,
        int matchingUnits,
        boolean reachable,
        String statusNote,
        Instant checkedAtUtc
) {}