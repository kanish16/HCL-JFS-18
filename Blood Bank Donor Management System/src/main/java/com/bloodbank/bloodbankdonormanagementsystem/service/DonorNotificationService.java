package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.NotificationResultDto;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import com.bloodbank.bloodbankdonormanagementsystem.strategy.CompatibilityStrategy;
import com.bloodbank.bloodbankdonormanagementsystem.util.NotificationTemplates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/**
 * Separation of Concerns: services contain application orchestration and delegate storage through repositories/adapters.
 */

public class DonorNotificationService {

    private static final Logger log = LoggerFactory.getLogger(DonorNotificationService.class);
    private static final int THREAD_POOL_SIZE = 4;
    private static final int MIN_LATENCY_MS = 350;
    private static final int JITTER_LATENCY_MS = 350;
    private static final double FAILURE_PROBABILITY = 0.25;

    private final ExecutorService notificationExecutor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    private final CrudRepository<Donor, String> donorRepo;
    private final Clock clock;

    public DonorNotificationService(CrudRepository<Donor, String> donorRepo) {
        this(donorRepo, Clock.systemUTC());
    }

    public DonorNotificationService(CrudRepository<Donor, String> donorRepo, Clock clock) {
        this.donorRepo = donorRepo;
        this.clock = clock;
    }

    public CompletableFuture<List<NotificationResultDto>> sendEmergencyAlertsAsync(BloodRequest request) {
        String correlationId = UUID.randomUUID().toString().substring(0, 8);
        CompatibilityStrategy strategy = CompatibilityStrategy.getStrategyForComponent(request.getComponentType());
        Set<String> compatibleGroups = strategy.getCompatibleDonorGroups(request.getBloodGroup());

        List<Donor> eligibleDonors = donorRepo.findAll().stream()
                .filter(Donor::isEligibleToDonate)
                .filter(d -> compatibleGroups.contains(d.getBloodGroup()))
                .toList();

        log.info("correlationId={} event=BROADCAST_INITIATED requestId={} candidateCount={}",
                correlationId, request.getRequestId(), eligibleDonors.size());

        if (eligibleDonors.isEmpty()) {
            return CompletableFuture.completedFuture(List.of());
        }

        List<CompletableFuture<NotificationResultDto>> futures = eligibleDonors.stream()
                .map(donor -> CompletableFuture.supplyAsync(
                                () -> dispatchSingleAlert(donor, request, correlationId), notificationExecutor)
                        .exceptionally(ex -> handleDispatchFailure(donor, correlationId, ex)))
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream().map(CompletableFuture::join).toList());
    }

    private NotificationResultDto dispatchSingleAlert(Donor donor, BloodRequest request, String correlationId) {
        simulateGatewayLatency();
        if (donor.getPhone().endsWith("0") || Math.random() < FAILURE_PROBABILITY) {
            throw new IllegalStateException("SMS Gateway 503: Carrier timeout");
        }

        String formattedPayload = NotificationTemplates.renderEmergencyDonorAlert(donor, request, correlationId);
        log.info("correlationId={} event=ALERT_DELIVERED donorId={} payloadBytes={}",
                correlationId, donor.getDonorId(), formattedPayload.length());

        return new NotificationResultDto(
                correlationId,
                donor.getDonorId(),
                NotificationResultDto.maskPhone(donor.getPhone()),
                true,
                "DELIVERED (" + request.getBloodGroup() + " @ " + request.getHospitalName() + ")",
                Instant.now(clock)
        );
    }

    private NotificationResultDto handleDispatchFailure(Donor donor, String correlationId, Throwable ex) {
        String reason = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
        log.warn("correlationId={} event=ALERT_FALLBACK donorId={} reason={}",
                correlationId, donor.getDonorId(), reason);

        return new NotificationResultDto(
                correlationId,
                donor.getDonorId(),
                NotificationResultDto.maskPhone(donor.getPhone()),
                false,
                "FALLBACK: " + reason,
                Instant.now(clock)
        );
    }

    private void simulateGatewayLatency() {
        try {
            Thread.sleep(MIN_LATENCY_MS + (long) (Math.random() * JITTER_LATENCY_MS));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Notification worker interrupted", e);
        }
    }

    public void shutdown() {
        notificationExecutor.shutdown();
    }
}