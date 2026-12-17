package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.PartnerStockResultDto;
import com.bloodbank.bloodbankdonormanagementsystem.strategy.CompatibilityStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
/**
 * Separation of Concerns: services contain application orchestration and delegate storage through repositories/adapters.
 */

public class NetworkAvailabilityService {

    private static final Logger log = LoggerFactory.getLogger(NetworkAvailabilityService.class);
    private static final int NETWORK_TIMEOUT_MS = 1200;

    private final ExecutorService networkExecutor = Executors.newFixedThreadPool(4);
    private final Clock clock = Clock.systemUTC();

    private static final List<String> PARTNER_BANKS = List.of(
            "Coimbatore Central Blood Bank",
            "KG Hospital Blood Center",
            "GKNM Regional Transfusion Hub",
            "PSG Medical Trust Bank"
    );

    private static final Map<String, Map<String, Integer>> REMOTE_STOCK = Map.of(
            "Coimbatore Central Blood Bank", Map.of("O-", 2, "O+", 5, "A+", 4, "B+", 3),
            "KG Hospital Blood Center", Map.of("O+", 3, "A-", 2, "AB+", 1),
            "GKNM Regional Transfusion Hub", Map.of("O-", 1, "B-", 2, "B+", 4),
            "PSG Medical Trust Bank", Map.of("A+", 6, "O+", 2, "AB-", 1)
    );

    public CompletableFuture<List<PartnerStockResultDto>> checkNetworkAvailabilityAsync(
            String bloodGroup, String componentType) {
        CompatibilityStrategy strategy = CompatibilityStrategy.getStrategyForComponent(componentType);
        Set<String> compatibleGroups = strategy.getCompatibleDonorGroups(bloodGroup);

        List<CompletableFuture<PartnerStockResultDto>> futures = PARTNER_BANKS.stream()
                .map(bank -> CompletableFuture.supplyAsync(
                                () -> queryPartnerNode(bank, compatibleGroups, componentType), networkExecutor)
                        .orTimeout(NETWORK_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                        .exceptionally(ex -> {
                            log.warn("event=PARTNER_NODE_UNREACHABLE bank={} reason={}", bank, ex.getMessage());
                            return new PartnerStockResultDto(
                                    bank, 0, false, "NODE OFFLINE / TIMEOUT", Instant.now(clock));
                        }))
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream().map(CompletableFuture::join).toList());
    }

    private PartnerStockResultDto queryPartnerNode(
            String bankName, Set<String> compatibleGroups, String componentType) {
        try {
            Thread.sleep(300 + (long) (Math.random() * 1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Partner query interrupted", e);
        }

        if (bankName.contains("PSG") && Math.random() < 0.35) {
            throw new IllegalStateException("HTTP 502 Bad Gateway");
        }

        Map<String, Integer> stock = REMOTE_STOCK.getOrDefault(bankName, Map.of());
        int totalCompatible = compatibleGroups.stream()
                .mapToInt(bg -> stock.getOrDefault(bg, 0))
                .sum();

        return new PartnerStockResultDto(
                bankName,
                totalCompatible,
                true,
                "ONLINE (" + totalCompatible + " compatible " + componentType + ")",
                Instant.now(clock)
        );
    }

    public void shutdown() {
        networkExecutor.shutdown();
    }
}