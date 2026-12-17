package com.bloodbank.bloodbankdonormanagementsystem.persistence.entity;

import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

// [CONCEPT: JPA Entity & Constraints] Maps the donor table with column constraints and a donor-to-units relationship.
@Entity
@Table(name = "donors")
public class DonorJpaEntity {

    @Id
    @Column(name = "donor_id", length = 20, nullable = false)
    private String donorId;

    @Column(name = "full_name", length = 100, nullable = false)
    private String fullName;

    @Column(name = "age", nullable = false)
    private int age;

    @Column(name = "weight_kg", precision = 5, scale = 2, nullable = false)
    private BigDecimal weightKg;

    @Column(name = "blood_group", length = 5, nullable = false)
    private String bloodGroup;

    @Column(name = "phone", length = 15, nullable = false, unique = true)
    private String phone;

    @Column(name = "last_donation_date")
    private LocalDate lastDonationDate;

    @Column(name = "eligible", nullable = false)
    private boolean eligible = true;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "created_at_utc", nullable = false, updatable = false)
    private Instant createdAtUtc;

    @Column(name = "updated_at_utc", nullable = false)
    private Instant updatedAtUtc;

    @OneToMany(mappedBy = "donor", fetch = FetchType.LAZY)
    private java.util.List<BloodUnitJpaEntity> donatedUnits = new java.util.ArrayList<>();

    protected DonorJpaEntity() {
    }

    public static DonorJpaEntity fromDomain(Donor donor, Instant nowUtc) {
        DonorJpaEntity entity = new DonorJpaEntity();
        entity.donorId = donor.getDonorId();
        entity.fullName = donor.getName();
        entity.age = donor.getAge();
        entity.weightKg = BigDecimal.valueOf(donor.getWeightKg());
        entity.bloodGroup = donor.getBloodGroup();
        entity.phone = donor.getPhone();
        entity.lastDonationDate = donor.getLastDonationDate().orElse(null);
        entity.eligible = true;
        entity.createdAtUtc = nowUtc;
        entity.updatedAtUtc = nowUtc;
        return entity;
    }

    public void updateFromDomain(Donor donor, Instant nowUtc) {
        this.fullName = donor.getName();
        this.age = donor.getAge();
        this.weightKg = BigDecimal.valueOf(donor.getWeightKg());
        this.bloodGroup = donor.getBloodGroup();
        this.phone = donor.getPhone();
        this.lastDonationDate = donor.getLastDonationDate().orElse(null);
        this.updatedAtUtc = nowUtc;
    }

    public Donor toDomain() {
        return new Donor(
                donorId,
                fullName,
                age,
                weightKg.doubleValue(),
                bloodGroup,
                phone,
                lastDonationDate
        );
    }

    public String getDonorId() {
        return donorId;
    }
}