package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.*;
import com.bloodbank.bloodbankdonormanagementsystem.exception.DonorIneligibleException;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

// [CONCEPT: Service Separation] Coordinates domain and repository operations without exposing persistence entities to controllers.
@Service
public class DonorManagementService {

    private static final Logger log = LoggerFactory.getLogger(DonorManagementService.class);
    private static final int DONATION_COOLDOWN_DAYS = 90;

    private final CrudRepository<Donor, String> donorRepository;
    private final CrudRepository<BloodUnit, String> bloodUnitRepository;
    private final Clock clock;
    private final String persistenceMode;

    public DonorManagementService(
            CrudRepository<Donor, String> donorRepository,
            CrudRepository<BloodUnit, String> bloodUnitRepository,
            Clock clock,
            @Value("${app.persistence.mode:IN_MEMORY}") String persistenceMode) {
        this.donorRepository = Objects.requireNonNull(donorRepository, "donorRepository is required");
        this.bloodUnitRepository = Objects.requireNonNull(bloodUnitRepository, "bloodUnitRepository is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
        this.persistenceMode = persistenceMode;
    }

    public DonorEligibilityDto registerDonor(DonorRegistrationRequest request) {
        Objects.requireNonNull(request, "DonorRegistrationRequest is required");
        String correlationId = UUID.randomUUID().toString().substring(0, 8);

        Donor donor = new Donor(
                request.fullName(),
                request.age(),
                request.weightKg(),
                request.bloodGroup(),
                request.phone()
        );
        donor.validateEligibilityForDonation();
        donorRepository.save(donor);

        LocalDate todayUtc = LocalDate.now(clock);
        log.info("correlationId={} event=DONOR_REGISTERED donorId={} bloodGroup={} mode={}",
                correlationId, donor.getDonorId(), donor.getBloodGroup(), persistenceMode);

        return DonorEligibilityDto.fromDonor(donor, true, todayUtc, persistenceMode);
    }

    public DonorEligibilityDto evaluateDonorEligibility(String donorId) {
        Donor donor = findRequiredDonor(donorId);
        LocalDate todayUtc = LocalDate.now(clock);
        LocalDate nextEligible = calculateNextEligibleDate(donor, todayUtc);
        boolean eligibleNow = isCurrentlyEligible(donor, todayUtc, nextEligible);

        return DonorEligibilityDto.fromDonor(donor, eligibleNow, nextEligible, persistenceMode);
    }

    public List<DonorEligibilityDto> findEligibleDonorsByBloodGroup(String bloodGroup) {
        if (bloodGroup == null || bloodGroup.isBlank()) {
            throw new IllegalArgumentException("Blood group must not be blank.");
        }
        return findAllDonors(bloodGroup, true);
    }

    public List<DonorEligibilityDto> findAllDonors(String bloodGroup, boolean eligibleOnly) {
        LocalDate todayUtc = LocalDate.now(clock);
        String normalizedGroup = (bloodGroup == null || bloodGroup.isBlank())
                ? null
                : bloodGroup.trim().toUpperCase();

        return donorRepository.findAll().stream()
                .filter(d -> normalizedGroup == null || d.getBloodGroup().equalsIgnoreCase(normalizedGroup))
                .map(d -> {
                    LocalDate nextEligible = calculateNextEligibleDate(d, todayUtc);
                    boolean eligibleNow = isCurrentlyEligible(d, todayUtc, nextEligible);
                    return DonorEligibilityDto.fromDonor(d, eligibleNow, nextEligible, persistenceMode);
                })
                .filter(dto -> !eligibleOnly || dto.eligibleNow())
                .toList();
    }

    public DonorEligibilityDto findDonorById(String donorId) {
        return evaluateDonorEligibility(donorId);
    }

    public DonorEligibilityDetailDto getDetailedEligibility(String donorId) {
        Donor donor = findRequiredDonor(donorId);
        LocalDate todayUtc = LocalDate.now(clock);
        LocalDate nextEligible = calculateNextEligibleDate(donor, todayUtc);
        boolean eligibleNow = isCurrentlyEligible(donor, todayUtc, nextEligible);
        long remainingDays = eligibleNow ? 0L : ChronoUnit.DAYS.between(todayUtc, nextEligible);

        return new DonorEligibilityDetailDto(
                donor.getDonorId(),
                donor.getBloodGroup(),
                eligibleNow,
                donor.getLastDonationDate().orElse(null),
                nextEligible,
                remainingDays
        );
    }

    public DonorEligibilityDto updateDonor(String donorId, DonorUpdateRequest update) {
        Donor existing = findRequiredDonor(donorId);
        double updatedWeight = update.weightKg() != null ? update.weightKg() : existing.getWeightKg();
        String updatedPhone = update.phone() != null ? update.phone() : existing.getPhone();

        existing.updateContactAndWeight(updatedWeight, updatedPhone);
        donorRepository.save(existing);

        LocalDate todayUtc = LocalDate.now(clock);
        LocalDate nextEligible = calculateNextEligibleDate(existing, todayUtc);
        boolean eligibleNow = isCurrentlyEligible(existing, todayUtc, nextEligible);

        log.info("event=DONOR_UPDATED donorId={} mode={}", donorId, persistenceMode);
        return DonorEligibilityDto.fromDonor(existing, eligibleNow, nextEligible, persistenceMode);
    }

    public List<DonorDonationDto> getDonationsForDonor(String donorId) {
        findRequiredDonor(donorId);
        return bloodUnitRepository.findAll().stream()
                .filter(unit -> donorId.equals(unit.getDonorId()))
                .sorted(Comparator.comparing(BloodUnit::getCollectionDate).reversed())
                .map(DonorDonationDto::fromBloodUnit)
                .toList();
    }

    @Transactional
    public DonorDonationDto recordDonationForDonor(String donorId, DonorDonationRequest request) {
        Objects.requireNonNull(request, "DonorDonationRequest is required");
        Donor donor = findRequiredDonor(donorId);
        LocalDate todayUtc = LocalDate.now(clock);
        LocalDate nextEligible = calculateNextEligibleDate(donor, todayUtc);

        if (todayUtc.isBefore(nextEligible)) {
            throw new DonorIneligibleException(
                    "Donor '" + donorId + "' is in 90-day cooldown until " + nextEligible + ".",
                    nextEligible);
        }
        donor.validateEligibilityForDonation();

        BloodUnit unit = new BloodUnit(donor.getDonorId(), donor.getBloodGroup(), request.componentType());
        bloodUnitRepository.save(unit);
        donor.setLastDonationDate(todayUtc);
        donorRepository.save(donor);

        log.info("event=DONOR_DONATION_RECORDED donorId={} unitBarcode={} componentType={} mode={}",
                donorId, unit.getBarcode(), unit.getComponentType(), persistenceMode);

        return DonorDonationDto.fromBloodUnit(unit);
    }

    private Donor findRequiredDonor(String donorId) {
        return donorRepository.findById(donorId)
                .orElseThrow(() -> new NoSuchElementException("Donor ID '" + donorId + "' not found."));
    }

    private LocalDate calculateNextEligibleDate(Donor donor, LocalDate todayUtc) {
        return donor.getLastDonationDate()
                .map(lastDate -> {
                    LocalDate cooldownEnd = lastDate.plusDays(DONATION_COOLDOWN_DAYS);
                    return cooldownEnd.isAfter(todayUtc) ? cooldownEnd : todayUtc;
                })
                .orElse(todayUtc);
    }

    private boolean isCurrentlyEligible(Donor donor, LocalDate todayUtc, LocalDate nextEligible) {
        if (todayUtc.isBefore(nextEligible)) {
            return false;
        }
        try {
            donor.validateEligibilityForDonation();
            return true;
        } catch (DonorIneligibleException ex) {
            return false;
        }
    }

    public String getActivePersistenceMode() {
        return persistenceMode;
    }

    public org.springframework.data.domain.Page<DonorEligibilityDto> findDonorsPage(
            String bloodGroup,
            boolean eligibleOnly,
            org.springframework.data.domain.Pageable pageable) {
        LocalDate todayUtc = LocalDate.now(clock);
        String normalizedGroup = (bloodGroup == null || bloodGroup.isBlank())
                ? null
                : bloodGroup.trim().toUpperCase();

        List<DonorEligibilityDto> filtered = donorRepository.findAll().stream()
                .filter(d -> normalizedGroup == null || d.getBloodGroup().equalsIgnoreCase(normalizedGroup))
                .map(d -> {
                    LocalDate nextEligible = calculateNextEligibleDate(d, todayUtc);
                    boolean eligibleNow = isCurrentlyEligible(d, todayUtc, nextEligible);
                    return DonorEligibilityDto.fromDonor(d, eligibleNow, nextEligible, persistenceMode);
                })
                .filter(dto -> !eligibleOnly || dto.eligibleNow())
                .sorted(buildDonorComparator(pageable.getSort()))
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<DonorEligibilityDto> content = start >= filtered.size() ? List.of() : filtered.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(content, pageable, filtered.size());
    }

    private Comparator<DonorEligibilityDto> buildDonorComparator(org.springframework.data.domain.Sort sort) {
        Comparator<DonorEligibilityDto> comparator = Comparator.comparing(DonorEligibilityDto::donorId);
        for (org.springframework.data.domain.Sort.Order order : sort) {
            Comparator<DonorEligibilityDto> next = switch (order.getProperty()) {
                case "fullName" -> Comparator.comparing(DonorEligibilityDto::fullName, String.CASE_INSENSITIVE_ORDER);
                case "bloodGroup" -> Comparator.comparing(DonorEligibilityDto::bloodGroup);
                case "nextEligibleDate" -> Comparator.comparing(DonorEligibilityDto::nextEligibleDate);
                default -> Comparator.comparing(DonorEligibilityDto::donorId);
            };
            if (order.isDescending()) {
                next = next.reversed();
            }
            comparator = next;
        }
        return comparator;
    }
}