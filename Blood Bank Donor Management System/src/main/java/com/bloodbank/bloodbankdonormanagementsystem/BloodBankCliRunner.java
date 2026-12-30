package com.bloodbank.bloodbankdonormanagementsystem;

import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorEligibilityDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorRegistrationRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.NotificationResultDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.PartnerStockResultDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.UnitIssuanceResultDto;
import com.bloodbank.bloodbankdonormanagementsystem.exception.BloodBankException;
import com.bloodbank.bloodbankdonormanagementsystem.exception.DonorIneligibleException;
import com.bloodbank.bloodbankdonormanagementsystem.exception.IncompatibleBloodUnitException;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.DonationCamp;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import com.bloodbank.bloodbankdonormanagementsystem.service.BloodBankReportingService;
import com.bloodbank.bloodbankdonormanagementsystem.service.DonorManagementService;
import com.bloodbank.bloodbankdonormanagementsystem.service.DonorNotificationService;
import com.bloodbank.bloodbankdonormanagementsystem.service.NetworkAvailabilityService;
import com.bloodbank.bloodbankdonormanagementsystem.service.UnitIssuanceService;
import com.bloodbank.bloodbankdonormanagementsystem.strategy.CompatibilityStrategy;
import com.bloodbank.bloodbankdonormanagementsystem.util.CsvDataLoader;
import com.bloodbank.bloodbankdonormanagementsystem.util.NotificationTemplates;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "app.cli.enabled", havingValue = "true", matchIfMissing = true)
public class BloodBankCliRunner implements CommandLineRunner {

    private static final int EXPIRY_ALERT_DAYS = 3;
    private static final int ASYNC_TIMEOUT_SECONDS = 5;

    private final CrudRepository<Donor, String> donorRepository;
    private final CrudRepository<BloodUnit, String> bloodUnitRepository;
    private final CrudRepository<BloodRequest, String> bloodRequestRepository;
    private final CrudRepository<DonationCamp, String> donationCampRepository;
    private final DonorManagementService donorManagementService;

    private BloodBankReportingService reportingService;
    private DonorNotificationService notificationService;
    private NetworkAvailabilityService networkService;
    private UnitIssuanceService issuanceService;
    private Scanner scanner;

    public BloodBankCliRunner(
            CrudRepository<Donor, String> donorRepository,
            CrudRepository<BloodUnit, String> bloodUnitRepository,
            CrudRepository<BloodRequest, String> bloodRequestRepository,
            CrudRepository<DonationCamp, String> donationCampRepository,
            DonorManagementService donorManagementService) {
        this.donorRepository = donorRepository;
        this.bloodUnitRepository = bloodUnitRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.donationCampRepository = donationCampRepository;
        this.donorManagementService = donorManagementService;
    }

    @Override
    public void run(String... args) {
        this.scanner = new Scanner(System.in);
        CsvDataLoader.loadDonorsFromCsv("data/donors.csv", donorRepository);
        CsvDataLoader.loadBloodUnitsFromCsv("data/blood_units.csv", bloodUnitRepository);

        this.reportingService = new BloodBankReportingService(donorRepository, bloodUnitRepository, bloodRequestRepository);
        this.notificationService = new DonorNotificationService(donorRepository);
        this.networkService = new NetworkAvailabilityService();
        this.issuanceService = new UnitIssuanceService(bloodRequestRepository, bloodUnitRepository);

        boolean running = true;
        do {
            printMenu();
            System.out.print("Select an option (0-10): ");
            if (!scanner.hasNextInt()) {
                System.out.println("\n[!] Invalid input: '" + scanner.next() + "'. Enter 0-10.\n");
                continue;
            }
            int choice = scanner.nextInt();
            scanner.nextLine();
            running = dispatchMenuChoice(choice);
        } while (running);
    }

    private boolean dispatchMenuChoice(int choice) {
        try {
            switch (choice) {
                case 1 -> handleRegisterDonor();
                case 2 -> handleRecordDonation();
                case 3 -> reportingService.generateFefoExpiryReport();
                case 4 -> handleRaiseHospitalRequest();
                case 5 -> handleSuggestCompatibleUnits();
                case 6 -> handleIssueUnits();
                case 7 -> reportingService.generateExpiryAlertReport(EXPIRY_ALERT_DAYS);
                case 8 -> reportingService.generateStockDashboardReport();
                case 9 -> handleEmergencyBroadcast();
                case 10 -> handleNetworkStockCheck();
                case 0 -> {
                    notificationService.shutdown();
                    networkService.shutdown();
                    System.out.println("\nSession closed.");
                    return false;
                }
                default -> System.out.println("\n[!] Choice out of range (0-10).\n");
            }
        } catch (DonorIneligibleException | IncompatibleBloodUnitException ex) {
            System.out.println("\n[BUSINESS RULE VIOLATION] " + ex.getMessage() + "\n");
        } catch (BloodBankException | IllegalArgumentException ex) {
            System.out.println("\n[VALIDATION ERROR] " + ex.getMessage() + "\n");
        } catch (Exception ex) {
            System.out.println("\n[SYSTEM ERROR] " + ex.getMessage() + "\n");
        }
        return true;
    }

    private void printMenu() {
        System.out.println("""
                -----------------------------------------------------------------
                1.  [FR1]  Register Donor & View Eligibility Date
                2.  [FR2]  Record Donation & Create Blood Unit
                3.  [FR3]  Compute Unit Expiry by Component Type (FEFO)
                4.  [FR4]  Raise Hospital Blood Request
                5.  [FR5]  Suggest Compatible Units (Lambda Strategy)
                6.  [FR6]  Issue Units Against Request (Sealed State)
                7.  [FR7]  View Expiry Alerts (Expiring in 3 Days)
                8.  [FR8]  View Stock Dashboard by Blood Group
                9.  [FR9]  Emergency Async Donor Broadcast (CompletableFuture)
                10. [FR10] Parallel Regional Network Stock Check
                0.  Exit
                -----------------------------------------------------------------""");
    }

    private void handleRegisterDonor() {
        System.out.print("Full Name: ");
        String name = scanner.nextLine();
        System.out.print("Age (18-65): ");
        int age = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Weight (kg): ");
        double weight = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Blood Group: ");
        String bloodGroup = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        DonorRegistrationRequest dto = new DonorRegistrationRequest(name, age, weight, bloodGroup, phone);
        DonorEligibilityDto registered = donorManagementService.registerDonor(dto);

        System.out.printf("\n[SUCCESS] Donor Registered: %s | Blood: %s | Phone: %s | Next Eligible: %s [%s]\n\n",
                registered.donorId(), registered.bloodGroup(), registered.maskedPhone(),
                registered.nextEligibleDate(), registered.persistenceMode());
    }

    private void handleRecordDonation() {
        System.out.print("Donor ID: ");
        String donorId = scanner.nextLine().trim();
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new IllegalArgumentException("Donor ID '" + donorId + "' not found."));

        donor.validateEligibilityForDonation();
        System.out.print("Component Type (WHOLE_BLOOD / PRBC / PLATELETS / FFP): ");
        String component = scanner.nextLine().trim().toUpperCase();

        BloodUnit unit = new BloodUnit(donor.getDonorId(), donor.getBloodGroup(), component);
        bloodUnitRepository.save(unit);
        donor.setLastDonationDate(LocalDate.now(Clock.systemUTC()));

        System.out.println("\n[SUCCESS] Unit Bagged: " + unit.getBarcode() + " | Expiry: " + unit.getExpiryDate() + "\n");
    }

    private void handleRaiseHospitalRequest() {
        System.out.print("Hospital Name: ");
        String hospital = scanner.nextLine().trim();
        System.out.print("Required Blood Group: ");
        String bloodGroup = scanner.nextLine().trim().toUpperCase();
        System.out.print("Component Type (PRBC / FFP / PLATELETS): ");
        String component = scanner.nextLine().trim().toUpperCase();
        System.out.print("Units Required: ");
        int units = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Urgency (STAT / URGENT / ROUTINE): ");
        String urgency = scanner.nextLine().trim().toUpperCase();

        BloodRequest request = new BloodRequest(hospital, bloodGroup, component, units, urgency);
        bloodRequestRepository.save(request);
        System.out.println("\n[SUCCESS] Request Created: " + request.getRequestId() + "\n");
    }

    private void handleSuggestCompatibleUnits() {
        System.out.print("Request ID: ");
        String reqId = scanner.nextLine().trim();
        BloodRequest req = bloodRequestRepository.findById(reqId)
                .orElseThrow(() -> new IllegalArgumentException("Request ID '" + reqId + "' not found."));

        CompatibilityStrategy strategy = CompatibilityStrategy.getStrategyForComponent(req.getComponentType());
        Set<String> compatibleGroups = strategy.getCompatibleDonorGroups(req.getBloodGroup());

        List<BloodUnit> matches = bloodUnitRepository.findAll().stream()
                .filter(u -> u.getStatus().isAvailableForIssue())
                .filter(u -> u.getComponentType().equalsIgnoreCase(req.getComponentType()))
                .filter(u -> compatibleGroups.contains(u.getBloodGroup()))
                .sorted(Comparator.comparing(BloodUnit::getExpiryDate))
                .toList();

        if (matches.isEmpty()) {
            System.out.println("[ALERT] No matching units available.\n");
            return;
        }
        matches.forEach(u -> System.out.printf("-> %s | %s | Expiry: %s\n",
                u.getBarcode(), u.getBloodGroup(), u.getExpiryDate()));
    }

    private void handleIssueUnits() {
        System.out.print("Request ID: ");
        String reqId = scanner.nextLine().trim();
        System.out.print("Blood Unit Barcode: ");
        String barcode = scanner.nextLine().trim();

        BigDecimal standardProcessingFee = new BigDecimal("1450.00");
        UnitIssuanceResultDto receipt = issuanceService.issueUnitAtomically(
                reqId, barcode, standardProcessingFee, () -> true);

        System.out.printf("\n[SUCCESS] Atomic Issuance %s | Unit %s -> %s | Fee: INR %s | UTC: %s\n\n",
                receipt.issuanceId(), receipt.unitBarcode(), receipt.hospitalName(),
                receipt.processingFee(), receipt.issuedAtUtc());
    }

    private void handleEmergencyBroadcast() throws Exception {
        System.out.print("Target Hospital Request ID: ");
        String reqId = scanner.nextLine().trim();
        BloodRequest request = bloodRequestRepository.findById(reqId)
                .orElseThrow(() -> new IllegalArgumentException("Request ID '" + reqId + "' not found."));

        long start = System.currentTimeMillis();
        List<NotificationResultDto> results = notificationService
                .sendEmergencyAlertsAsync(request)
                .get(ASYNC_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - start;

        String correlationId = results.isEmpty() ? "NONE" : results.get(0).correlationId();
        long delivered = results.stream().filter(NotificationResultDto::success).count();

        System.out.println(NotificationTemplates.renderBroadcastAuditSummary(
                correlationId, request.getRequestId(), results.size(),
                delivered, results.size() - delivered, elapsed, Instant.now(Clock.systemUTC())));

        results.forEach(r -> System.out.printf("%-10s | %-12s | %-8s | %s%n",
                r.donorId(), r.maskedPhone(), r.success() ? "SENT" : "FALLBACK", r.statusDetail()));
        System.out.println();
    }

    private void handleNetworkStockCheck() throws Exception {
        System.out.print("Required Blood Group: ");
        String bloodGroup = scanner.nextLine().trim().toUpperCase();
        System.out.print("Component Type: ");
        String component = scanner.nextLine().trim().toUpperCase();

        List<PartnerStockResultDto> results = networkService
                .checkNetworkAvailabilityAsync(bloodGroup, component)
                .get(ASYNC_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        results.forEach(r -> System.out.printf("%-32s | %d units | %s%n",
                r.bankName(), r.matchingUnits(), r.statusNote()));
        System.out.println();
    }
}