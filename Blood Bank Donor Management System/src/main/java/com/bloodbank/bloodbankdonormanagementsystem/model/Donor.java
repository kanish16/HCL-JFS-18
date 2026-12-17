package com.bloodbank.bloodbankdonormanagementsystem.model;

import com.bloodbank.bloodbankdonormanagementsystem.BloodBankConstants;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
/**
 * Encapsulation and domain validation keep donor data consistent; e.g., updateContactAndWeight rejects weight below 50 kg.
 */

public class Donor extends BaseEntity {
    private static int idCounter = 1000;

    private final String donorId;
    private final String name;
    private final int age;
    private final String bloodGroup;
    private double weightKg;
    private String phone;
    private LocalDate lastDonationDate;

    public Donor(String name, int age, double weightKg, String bloodGroup, String phone) {
        this(name, age, weightKg, bloodGroup, phone, null);
    }

    // 6-arg constructor used by CsvDataLoader
    public Donor(
            String name,
            int age,
            double weightKg,
            String bloodGroup,
            String phone,
            LocalDate lastDonationDate) {
        super("DNR-" + (++idCounter));
        validateName(name);
        validateAge(age);
        validateWeight(weightKg);
        validateBloodGroup(bloodGroup);
        validatePhone(phone);

        this.donorId = getId();
        this.name = name.trim();
        this.age = age;
        this.weightKg = weightKg;
        this.bloodGroup = bloodGroup.trim().toUpperCase();
        this.phone = phone.trim();
        this.lastDonationDate = lastDonationDate;
    }

    // Rehydration constructor (loads existing donor from PostgreSQL without incrementing idCounter)
    public Donor(
            String donorId,
            String name,
            int age,
            double weightKg,
            String bloodGroup,
            String phone,
            LocalDate lastDonationDate) {
        super(Objects.requireNonNull(donorId, "Donor ID cannot be null").trim());
        validateName(name);
        validateAge(age);
        validateWeight(weightKg);
        validateBloodGroup(bloodGroup);
        validatePhone(phone);

        this.donorId = getId();
        this.name = name.trim();
        this.age = age;
        this.weightKg = weightKg;
        this.bloodGroup = bloodGroup.trim().toUpperCase();
        this.phone = phone.trim();
        this.lastDonationDate = lastDonationDate;
    }

    public static synchronized void syncIdCounter(int maxExistingNumber) {
        if (maxExistingNumber > idCounter) {
            idCounter = maxExistingNumber;
        }
    }

    // [CONCEPT: Encapsulation] Mutations validate weight and phone before changing private fields.
    public void updateContactAndWeight(double newWeightKg, String newPhone) {
        validateWeight(newWeightKg);
        validatePhone(newPhone);
        this.weightKg = newWeightKg;
        this.phone = newPhone.trim();
    }

    public void validateEligibilityForDonation() {
        validateEligibilityForDonation(LocalDate.now(Clock.systemUTC()));
    }

    public void validateEligibilityForDonation(LocalDate asOfDate) {
        if (!isEligibleToDonate(asOfDate)) {
            throw new IllegalStateException(
                    "Donor " + donorId + " is not eligible until " + getNextEligibleDate(asOfDate));
        }
    }

    public void setLastDonationDate(LocalDate lastDonationDate) {
        this.lastDonationDate = Objects.requireNonNull(lastDonationDate, "Last donation date cannot be null");
    }

    public void recordDonation(LocalDate donationDate) {
        Objects.requireNonNull(donationDate, "Donation date cannot be null");
        validateEligibilityForDonation(donationDate);
        this.lastDonationDate = donationDate;
    }

    public boolean isEligibleToDonate(LocalDate asOfDate) {
        Objects.requireNonNull(asOfDate, "Reference date cannot be null");
        if (lastDonationDate == null) {
            return true;
        }
        LocalDate nextEligible = lastDonationDate.plusDays(BloodBankConstants.WHOLE_BLOOD_COOLDOWN_DAYS);
        return !asOfDate.isBefore(nextEligible);
    }

    public boolean isEligibleToDonate() {
        return isEligibleToDonate(LocalDate.now(Clock.systemUTC()));
    }

    public LocalDate getNextEligibleDate(LocalDate asOfDate) {
        Objects.requireNonNull(asOfDate, "Reference date cannot be null");
        if (lastDonationDate == null) {
            return asOfDate;
        }
        return lastDonationDate.plusDays(BloodBankConstants.WHOLE_BLOOD_COOLDOWN_DAYS);
    }

    public String getMaskedPhone() {
        if (phone == null || phone.length() < 4) {
            return "****";
        }
        return "******" + phone.substring(phone.length() - 4);
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Donor name cannot be blank");
        }
    }

    private static void validateAge(int age) {
        if (age < 18 || age > 65) {
            throw new IllegalArgumentException("Donor age must be between 18 and 65");
        }
    }

    private static void validateWeight(double weightKg) {
        if (weightKg < 50.0) {
            throw new IllegalArgumentException("Donor weight must be at least 50.0 kg");
        }
    }

    private static void validateBloodGroup(String bloodGroup) {
        if (bloodGroup == null || bloodGroup.isBlank()) {
            throw new IllegalArgumentException("Blood group cannot be blank");
        }
    }

    private static void validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be blank");
        }
    }

    public String getDonorId() { return donorId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public double getWeightKg() { return weightKg; }
    public String getBloodGroup() { return bloodGroup; }
    public String getPhone() { return phone; }
    public Optional<LocalDate> getLastDonationDate() { return Optional.ofNullable(lastDonationDate); }
}