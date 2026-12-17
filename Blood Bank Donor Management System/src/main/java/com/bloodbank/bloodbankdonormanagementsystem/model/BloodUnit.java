package com.bloodbank.bloodbankdonormanagementsystem.model;

import com.bloodbank.bloodbankdonormanagementsystem.BloodBankConstants;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;
/**
 * Encapsulation: unit status changes and expiry rules are controlled by domain methods, not direct field changes.
 */

public class BloodUnit extends BaseEntity {
    private static int unitCounter = 5000;

    private static final Map<String, UnaryOperator<LocalDate>> EXPIRY_CALCULATORS = Map.of(
            "PLATELETS", date -> date.plusDays(BloodBankConstants.SHELF_LIFE_PLATELETS_DAYS),
            "PRBC", date -> date.plusDays(BloodBankConstants.SHELF_LIFE_PRBC_DAYS),
            "FFP", date -> date.plusDays(BloodBankConstants.SHELF_LIFE_FFP_DAYS),
            "WHOLE_BLOOD", date -> date.plusDays(BloodBankConstants.SHELF_LIFE_WHOLE_BLOOD_DAYS)
    );

    private final String barcode;
    private final String donorId;
    private final String bloodGroup;
    private final String componentType;
    private final LocalDate collectionDate;
    private final LocalDate expiryDate;
    private UnitStatus status;
    private long version;

    public BloodUnit(String donorId, String bloodGroup, String componentType) {
        this(donorId, bloodGroup, componentType, LocalDate.now(Clock.systemUTC()));
    }

    public BloodUnit(String donorId, String bloodGroup, String componentType, LocalDate collectionDate) {
        super("UNT-" + (++unitCounter));
        this.barcode = getId();
        this.donorId = Objects.requireNonNull(donorId, "Donor ID cannot be null");
        this.bloodGroup = Objects.requireNonNull(bloodGroup, "Blood group cannot be null");
        this.componentType = Objects.requireNonNull(componentType, "Component type cannot be null").toUpperCase();
        this.collectionDate = Objects.requireNonNull(collectionDate, "Collection date cannot be null");

        this.expiryDate = EXPIRY_CALCULATORS
                .getOrDefault(this.componentType, date -> date.plusDays(BloodBankConstants.SHELF_LIFE_WHOLE_BLOOD_DAYS))
                .apply(collectionDate);

        this.status = new UnitStatus.Available();
        this.version = 0L;
    }

    // Rehydration Constructor (Loads existing blood unit from PostgreSQL without generating a new barcode)
    public BloodUnit(
            String barcode,
            String donorId,
            String bloodGroup,
            String componentType,
            LocalDate collectionDate,
            LocalDate expiryDate,
            UnitStatus status) {
        super(Objects.requireNonNull(barcode, "Barcode is required").trim());

        if (barcode.isBlank()) {
            throw new IllegalArgumentException("Barcode cannot be blank");
        }
        if (donorId == null || donorId.isBlank()) {
            throw new IllegalArgumentException("Donor ID is required");
        }
        if (bloodGroup == null || bloodGroup.isBlank()) {
            throw new IllegalArgumentException("Blood group is required");
        }
        if (componentType == null || componentType.isBlank()) {
            throw new IllegalArgumentException("Component type is required");
        }

        this.barcode = getId();
        this.donorId = donorId.trim();
        this.bloodGroup = bloodGroup.trim().toUpperCase();
        this.componentType = componentType.trim().toUpperCase();
        this.collectionDate = Objects.requireNonNull(collectionDate, "Collection date is required");
        this.expiryDate = Objects.requireNonNull(expiryDate, "Expiry date is required");
        this.status = Objects.requireNonNull(status, "UnitStatus is required");
        this.version = 0L;
    }

    public String getBarcode() { return barcode; }
    public String getDonorId() { return donorId; }
    public String getBloodGroup() { return bloodGroup; }
    public String getComponentType() { return componentType; }
    public LocalDate getCollectionDate() { return collectionDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public UnitStatus getStatus() { return status; }
    public long getVersion() { return version; }

    public void setStatus(UnitStatus status) {
        this.status = Objects.requireNonNull(status, "UnitStatus cannot be null");
    }

    public void incrementVersion() {
        this.version++;
    }

    public void setVersion(long version) {
        if (version < 0) {
            throw new IllegalArgumentException("Version cannot be negative");
        }
        this.version = version;
    }
    public static synchronized void syncUnitCounter(int maxExistingNumber) {
        if (maxExistingNumber > unitCounter) {
            unitCounter = maxExistingNumber;
        }
    }
}