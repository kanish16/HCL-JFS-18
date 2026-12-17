package com.bloodbank.bloodbankdonormanagementsystem.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

// [CONCEPT: JPA Relationships] Models issuance as lazy many-to-one and one-to-one associations.
@Entity
@Table(name = "unit_issuances")
public class UnitIssuanceJpaEntity {

    @Id
    @Column(name = "issuance_id", length = 20, nullable = false)
    private String issuanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private BloodRequestJpaEntity bloodRequest;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_barcode", nullable = false, unique = true)
    private BloodUnitJpaEntity bloodUnit;

    @Column(name = "processing_fee", precision = 10, scale = 2, nullable = false)
    private BigDecimal processingFee;

    @Column(name = "issued_at_utc", nullable = false, updatable = false)
    private Instant issuedAtUtc;

    protected UnitIssuanceJpaEntity() {
    }

    public UnitIssuanceJpaEntity(
            String issuanceId,
            BloodRequestJpaEntity bloodRequest,
            BloodUnitJpaEntity bloodUnit,
            BigDecimal processingFee,
            Instant issuedAtUtc) {
        this.issuanceId = issuanceId;
        this.bloodRequest = bloodRequest;
        this.bloodUnit = bloodUnit;
        this.processingFee = processingFee;
        this.issuedAtUtc = issuedAtUtc;
    }

    public String getIssuanceId() { return issuanceId; }
    public BloodRequestJpaEntity getBloodRequest() { return bloodRequest; }
    public BloodUnitJpaEntity getBloodUnit() { return bloodUnit; }
    public BigDecimal getProcessingFee() { return processingFee; }
    public Instant getIssuedAtUtc() { return issuedAtUtc; }
}