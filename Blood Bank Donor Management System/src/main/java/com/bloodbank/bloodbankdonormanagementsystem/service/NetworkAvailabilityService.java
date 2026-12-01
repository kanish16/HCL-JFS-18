package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.strategy.CompatibilityStrategy;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;

public class NetworkAvailabilityService {

    private final ExecutorService networkExecutor = Executors.newFixedThreadPool(4);

    // Simulated partner blood banks in the regional network
    private static final List<String> PARTNER_BANKS = List.of(
            "Coimbatore Central Blood Bank",
            "KG Hospital Blood Center",
            "GKNM Regional Transfusion Hub",
            "PSG Medical Trust Bank"
    );

    // Simulated remote inventory snapshot per partner bank
    private static final Map<String, Map<String, Integer>> REMOTE_STOCK = Map.of(
            "Coimbatore Central Blood Bank", Map.of("O-", 2, "O+", 5, "A+", 4, "B+", 3),
            "KG Hospital Blood Center", Map.of("O+", 3, "A-", 2, "AB+", 1),
            "GKNM Regional Transfusion Hub", Map.of("O-", 1, "B-", 2, "B+", 4),
            "PSG Medical Trust Bank", Map.of("A+", 6, "O+", 2, "AB-", 1)
    );

    public record PartnerStockResult(String bankName, int matchingUnits, boolean reachable, String statusNote) {}

    /**
     * Queries all partner blood banks in parallel using CompletableFuture.
     * Any unreachable or timed-out node falls back cleanly without crashing.
     */
    public CompletableFuture<List<PartnerStockResult>> checkNetworkAvailabilityAsync(String bloodGroup, String componentType) {
        CompatibilityStrategy strategy = CompatibilityStrategy.getStrategyForComponent(componentType);
        Set<String> compatibleGroups = strategy.getCompatibleDonorGroups(bloodGroup);

        List<CompletableFuture<PartnerStockResult>> futures = PARTNER_BANKS.stream()
                .map(bank -> CompletableFuture.supplyAsync(() -> queryPartnerNode(bank, compatibleGroups, componentType), networkExecutor)
                        .orTimeout(1200, TimeUnit.MILLISECONDS)
                        .exceptionally(ex -> new PartnerStockResult(
                                bank,
                                0,
                                false,
                                "NODE OFFLINE / TIMEOUT: " + ex.getCause().getMessage()
                        )))
                .toList();

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .toList());
    }

    private PartnerStockResult queryPartnerNode(String bankName, Set<String> compatibleGroups, String componentType) {
        try {
            // Simulate varying REST API latency (300ms to 1400ms)
            Thread.sleep(300 + (long) (Math.random() * 1100));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Query interrupted", e);
        }

        // Simulate occasional HTTP 502 error on a partner node
        if (bankName.contains("PSG") && Math.random() < 0.35) {
            throw new RuntimeException("HTTP 502 Bad Gateway from " + bankName);
        }

        Map<String, Integer> stock = REMOTE_STOCK.getOrDefault(bankName, Map.of());
        int totalCompatible = compatibleGroups.stream()
                .mapToInt(bg -> stock.getOrDefault(bg, 0))
                .sum();

        return new PartnerStockResult(
                bankName,
                totalCompatible,
                true,
                "ONLINE (" + totalCompatible + " compatible " + componentType + " units)"
        );
    }

    public void shutdown() {
        networkExecutor.shutdown();
    }
}