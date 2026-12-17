package com.bloodbank.bloodbankdonormanagementsystem.persistence.entity;

import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.UnitStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

// [CONCEPT: JPA Relationship & Optimistic Locking] Uses a lazy many-to-one donor link and @Version concurrency control.
@Entity
@Table(name = "blood_units")
public class BloodUnitJpaEntity {

    @Id
    @Column(name = "barcode", length = 20, nullable = false)
    private String barcode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donor_id", nullable = false, insertable = false, updatable = false)
    private DonorJpaEntity donor;

    @Column(name = "donor_id", length = 20, nullable = false)
    private String donorId;

    @Column(name = "blood_group", length = 5, nullable = false)
    private String bloodGroup;

    @Column(name = "component_type", length = 20, nullable = false)
    private String componentType;

    @Column(name = "collection_date", nullable = false)
    private LocalDate collectionDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "created_at_utc", nullable = false, updatable = false)
    private Instant createdAtUtc;

    protected BloodUnitJpaEntity() {
    }

    public static BloodUnitJpaEntity fromDomain(BloodUnit unit, Instant nowUtc) {
        BloodUnitJpaEntity entity = new BloodUnitJpaEntity();
        entity.barcode = unit.getBarcode();
        entity.donorId = unit.getDonorId();
        entity.bloodGroup = unit.getBloodGroup();
        entity.componentType = unit.getComponentType();
        entity.collectionDate = unit.getCollectionDate();
        entity.expiryDate = unit.getExpiryDate();
        entity.status = toStatusString(unit.getStatus());
        entity.version = unit.getVersion();
        entity.createdAtUtc = nowUtc;
        return entity;
    }

    public BloodUnit toDomain() {
        BloodUnit unit = new BloodUnit(
                barcode,
                donorId,
                bloodGroup,
                componentType,
                collectionDate,
                expiryDate,
                fromStatusString(status)
        );
        unit.setVersion(version != null ? version : 0L);
        return unit;
    }

    public void setStatusFromDomain(UnitStatus domainStatus) {
        this.status = toStatusString(domainStatus);
    }

    private static String toStatusString(UnitStatus status) {
        return switch (status) {
            case UnitStatus.Available a -> "AVAILABLE";
            case UnitStatus.Reserved r -> "RESERVED";
            case UnitStatus.Issued i -> "ISSUED";
            case UnitStatus.Expired e -> "EXPIRED";
            case UnitStatus.Discarded d -> "DISCARDED";
        };
    }

    private static UnitStatus fromStatusString(String status) {
        return switch (status.toUpperCase()) {
            case "AVAILABLE" -> new UnitStatus.Available();
            case "RESERVED" -> new UnitStatus.Reserved("RESTORED", Instant.EPOCH);
            case "ISSUED" -> new UnitStatus.Issued("RESTORED", "RESTORED", Instant.EPOCH);
            case "EXPIRED" -> new UnitStatus.Expired(Instant.EPOCH);
            case "DISCARDED" -> new UnitStatus.Discarded("RESTORED", Instant.EPOCH);
            default -> throw new IllegalStateException("Unknown blood unit status in DB: " + status);
        };
    }

    public String getBarcode() { return barcode; }
    public String getDonorId() { return donorId; }
    public String getBloodGroup() { return bloodGroup; }
    public String getComponentType() { return componentType; }
    public LocalDate getCollectionDate() { return collectionDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getStatus() { return status; }
    public Long getVersion() { return version; }
    public DonorJpaEntity getDonor() { return donor; }
}