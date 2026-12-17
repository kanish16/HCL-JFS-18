package com.bloodbank.bloodbankdonormanagementsystem.model;

import java.time.Instant;
import java.util.Objects;
/**
 * Polymorphism: one sealed status interface represents AVAILABLE, RESERVED, ISSUED, EXPIRED, and DISCARDED variants.
 */

public sealed interface UnitStatus
        permits UnitStatus.Available, UnitStatus.Reserved, UnitStatus.Issued, UnitStatus.Expired, UnitStatus.Discarded {

    record Available() implements UnitStatus {}

    record Reserved(String requestId, Instant reservedAtUtc) implements UnitStatus {
        public Reserved {
            Objects.requireNonNull(requestId, "Request ID is required");
            Objects.requireNonNull(reservedAtUtc, "UTC timestamp is required");
        }
    }

    record Issued(String requestId, String hospitalName, Instant issuedAtUtc) implements UnitStatus {
        public Issued {
            Objects.requireNonNull(requestId, "Request ID is required");
            Objects.requireNonNull(hospitalName, "Hospital name is required");
            Objects.requireNonNull(issuedAtUtc, "UTC timestamp is required");
        }
    }

    record Expired(Instant detectedAtUtc) implements UnitStatus {
        public Expired {
            Objects.requireNonNull(detectedAtUtc, "UTC timestamp is required");
        }
    }

    record Discarded(String reason, Instant discardedAtUtc) implements UnitStatus {
        public Discarded {
            Objects.requireNonNull(reason, "Reason is required");
            Objects.requireNonNull(discardedAtUtc, "UTC timestamp is required");
        }
    }

    default boolean isAvailableForIssue() {
        return switch (this) {
            case Available a -> true;
            case Reserved r -> false;
            case Issued i -> false;
            case Expired e -> false;
            case Discarded d -> false;
        };
    }

    default String displayLabel() {
        return switch (this) {
            case Available a -> "AVAILABLE";
            case Reserved r -> "RESERVED (" + r.requestId() + ")";
            case Issued i -> "ISSUED (" + i.requestId() + ")";
            case Expired e -> "EXPIRED";
            case Discarded d -> "DISCARDED: " + d.reason();
        };
    }
}