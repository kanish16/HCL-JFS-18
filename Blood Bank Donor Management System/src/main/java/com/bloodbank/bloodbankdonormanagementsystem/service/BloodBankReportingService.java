package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.BloodUnitSummaryDto;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
/**
 * Separation of Concerns: services contain application orchestration and delegate storage through repositories/adapters.
 */

public class BloodBankReportingService {

    private final CrudRepository<Donor, String> donorRepo;
    private final CrudRepository<BloodUnit, String> unitRepo;
    private final CrudRepository<BloodRequest, String> requestRepo;
    private final Clock clock;

    public BloodBankReportingService(CrudRepository<Donor, String> donorRepo,
                                     CrudRepository<BloodUnit, String> unitRepo,
                                     CrudRepository<BloodRequest, String> requestRepo) {
        this(donorRepo, unitRepo, requestRepo, Clock.systemUTC());
    }

    public BloodBankReportingService(CrudRepository<Donor, String> donorRepo,
                                     CrudRepository<BloodUnit, String> unitRepo,
                                     CrudRepository<BloodRequest, String> requestRepo,
                                     Clock clock) {
        this.donorRepo = donorRepo;
        this.unitRepo = unitRepo;
        this.requestRepo = requestRepo;
        this.clock = clock;
    }

    public List<BloodUnitSummaryDto> getAvailableUnitsFefo() {
        return unitRepo.findAll().stream()
                .filter(u -> u.getStatus().isAvailableForIssue())
                .sorted(Comparator.comparing(BloodUnit::getExpiryDate)
                        .thenComparing(BloodUnit::getCollectionDate))
                .map(BloodUnitSummaryDto::fromEntity)
                .toList();
    }

    public void generateFefoExpiryReport() {
        System.out.println("\n--- [FR3] FEFO Inventory Expiry Report ---");
        List<BloodUnitSummaryDto> activeUnits = getAvailableUnitsFefo();
        if (activeUnits.isEmpty()) {
            System.out.println("[INFO] No available units in inventory.\n");
            return;
        }
        System.out.printf("%-10s | %-6s | %-12s | %-12s | %-12s | %-12s%n",
                "BARCODE", "GROUP", "COMPONENT", "COLLECTED", "EXPIRY", "STATUS");
        System.out.println("----------------------------------------------------------------------------");
        activeUnits.forEach(dto -> System.out.printf("%-10s | %-6s | %-12s | %-12s | %-12s | %-12s%n",
                dto.barcode(), dto.bloodGroup(), dto.componentType(),
                dto.collectionDate(), dto.expiryDate(), dto.statusLabel()));
        System.out.println();
    }

    public void generateExpiryAlertReport(int daysThreshold) {
        System.out.printf("\n--- [FR7] Critical Expiry Alert Report (Next %d Days, UTC) ---\n", daysThreshold);
        LocalDate todayUtc = LocalDate.now(clock);
        LocalDate alertLimit = todayUtc.plusDays(daysThreshold);

        List<BloodUnitSummaryDto> expiring = getAvailableUnitsFefo().stream()
                .filter(dto -> !dto.expiryDate().isBefore(todayUtc) && !dto.expiryDate().isAfter(alertLimit))
                .toList();

        if (expiring.isEmpty()) {
            System.out.printf("[INFO] Zero units expiring within the next %d days.\n\n", daysThreshold);
            return;
        }
        expiring.forEach(dto -> {
            long daysRemaining = ChronoUnit.DAYS.between(todayUtc, dto.expiryDate());
            System.out.printf("%-10s | %-6s | %-12s | %-12s | %d day(s)%n",
                    dto.barcode(), dto.bloodGroup(), dto.componentType(), dto.expiryDate(), daysRemaining);
        });
        System.out.println();
    }

    public void generateStockDashboardReport() {
        System.out.println("\n--- [FR8] Blood Inventory Metrics & Dashboard ---");
        List<BloodUnitSummaryDto> available = getAvailableUnitsFefo();

        Map<String, Long> countByGroup = available.stream()
                .collect(Collectors.groupingBy(BloodUnitSummaryDto::bloodGroup, Collectors.counting()));

        List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-").forEach(bg ->
                System.out.printf("%-6s : %d unit(s)%n", bg, countByGroup.getOrDefault(bg, 0L)));

        long openRequests = requestRepo.findAll().stream()
                .filter(r -> r.getStatus().isOpen())
                .count();

        System.out.println("Total Active Inventory Units : " + available.size());
        System.out.println("Open Hospital Requests       : " + openRequests);
        System.out.println("Total Registered Donors      : " + donorRepo.count() + "\n");
    }
}