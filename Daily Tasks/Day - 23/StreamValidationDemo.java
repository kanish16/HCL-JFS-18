import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class StreamValidationDemo {

    enum BloodGroup { O_NEG, A_POS, B_POS }
    enum UnitStatus { AVAILABLE, ISSUED }
    enum Urgency { CRITICAL, NORMAL }
    enum RequestStatus { OPEN, FULFILLED }

    record BloodUnit(String id, BloodGroup bloodGroup, UnitStatus status, LocalDate expiryDate) {}
    record Donor(String name, BloodGroup bloodGroup, boolean active, int totalVolumeMl) {}
    record BloodRequest(String id, Urgency urgency, RequestStatus status,
                        LocalDateTime createdAt, LocalDateTime fulfilledAt) {}

    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 12, 9);

        // 1. Verify Pipeline 1: Expiring AVAILABLE units within 0..7 days
        List<BloodUnit> units = List.of(
            new BloodUnit("U1", BloodGroup.O_NEG, UnitStatus.AVAILABLE, LocalDate.of(2026, 12, 12)), // +3d (match)
            new BloodUnit("U2", BloodGroup.O_NEG, UnitStatus.AVAILABLE, LocalDate.of(2026, 12, 16)), // +7d (match)
            new BloodUnit("U3", BloodGroup.O_NEG, UnitStatus.ISSUED,    LocalDate.of(2026, 12, 11)), // ISSUED (skip)
            new BloodUnit("U4", BloodGroup.O_NEG, UnitStatus.AVAILABLE, LocalDate.of(2026, 12, 7)),  // -2d expired (skip)
            new BloodUnit("U5", BloodGroup.A_POS, UnitStatus.AVAILABLE, LocalDate.of(2026, 12, 25)), // +16d (skip)
            new BloodUnit("U6", BloodGroup.B_POS, UnitStatus.AVAILABLE, LocalDate.of(2026, 12, 10))  // +1d (match)
        );

        Map<BloodGroup, Long> expiringCounts = units.stream()
            .filter(u -> u.status() == UnitStatus.AVAILABLE)
            .filter(u -> {
                long daysLeft = ChronoUnit.DAYS.between(today, u.expiryDate());
                return daysLeft >= 0 && daysLeft <= 7;
            })
            .collect(Collectors.groupingBy(BloodUnit::bloodGroup, Collectors.counting()));

        Map<BloodGroup, Long> expectedP1 = Map.of(BloodGroup.O_NEG, 2L, BloodGroup.B_POS, 1L);
        assertEquals("Pipeline 1 (Expiring Stock)", expectedP1, expiringCounts);

        // 2. Verify Pipeline 2: Top 2 active donors per blood group
        List<Donor> donors = List.of(
            new Donor("Karthik", BloodGroup.O_NEG, false, 2250), // suspended
            new Donor("Arun",    BloodGroup.O_NEG, true,  1800), // rank 1
            new Donor("Priya",   BloodGroup.O_NEG, true,  1350), // rank 2
            new Donor("Deepa",   BloodGroup.O_NEG, true,   900), // rank 3
            new Donor("Surya",   BloodGroup.B_POS, true,   900)  // single donor in group
        );

        Map<BloodGroup, List<String>> top2Donors = donors.stream()
            .filter(Donor::active)
            .collect(Collectors.groupingBy(
                Donor::bloodGroup,
                Collectors.collectingAndThen(
                    Collectors.toList(),
                    list -> list.stream()
                        .sorted(Comparator.comparingInt(Donor::totalVolumeMl).reversed())
                        .limit(2)
                        .map(Donor::name)
                        .toList()
                )
            ));

        Map<BloodGroup, List<String>> expectedP2 = Map.of(
            BloodGroup.O_NEG, List.of("Arun", "Priya"),
            BloodGroup.B_POS, List.of("Surya")
        );
        assertEquals("Pipeline 2 (Top 2 Donors)", expectedP2, top2Donors);

        // 3. Verify Pipeline 3: Average critical turnaround minutes
        LocalDateTime base = LocalDateTime.of(2026, 12, 9, 8, 0);
        List<BloodRequest> requests = List.of(
            new BloodRequest("R1", Urgency.CRITICAL, RequestStatus.FULFILLED, base, base.plusMinutes(30)),
            new BloodRequest("R2", Urgency.CRITICAL, RequestStatus.FULFILLED, base, base.plusMinutes(50)),
            new BloodRequest("R3", Urgency.CRITICAL, RequestStatus.OPEN,      base, null),
            new BloodRequest("R4", Urgency.NORMAL,   RequestStatus.FULFILLED, base, base.plusMinutes(10))
        );

        double avgMinutes = calculateAvgCriticalTurnaround(requests);
        double emptyAvg = calculateAvgCriticalTurnaround(List.of());

        assertEquals("Pipeline 3 (Active Critical Avg)", 40.0, avgMinutes);
        assertEquals("Pipeline 3 (Empty Fallback)", 0.0, emptyAvg);

        System.out.println("ALL 3 STREAM PIPELINES VERIFIED AGAINST KNOWN ANSWERS!");
    }

    private static double calculateAvgCriticalTurnaround(List<BloodRequest> requests) {
        return requests.stream()
            .filter(r -> r.urgency() == Urgency.CRITICAL)
            .filter(r -> r.status() == RequestStatus.FULFILLED && r.fulfilledAt() != null)
            .mapToLong(r -> Duration.between(r.createdAt(), r.fulfilledAt()).toMinutes())
            .average()
            .orElse(0.0);
    }

    private static void assertEquals(String label, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(label + " FAILED! Expected: " + expected + ", Got: " + actual);
        }
        System.out.println("[PASS] " + label + " -> " + actual);
    }
}