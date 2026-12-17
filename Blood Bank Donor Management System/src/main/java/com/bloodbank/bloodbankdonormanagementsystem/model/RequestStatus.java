package com.bloodbank.bloodbankdonormanagementsystem.model;

import java.time.Instant;
import java.util.Objects;
/**
 * OOP design: the model package combines encapsulation, inheritance, and domain behavior.
 */

public sealed interface RequestStatus
        permits RequestStatus.Pending, RequestStatus.Fulfilled, RequestStatus.Cancelled {

    record Pending() implements RequestStatus {}

    record Fulfilled(String issuedBarcode, Instant fulfilledAtUtc) implements RequestStatus {
        public Fulfilled {
            Objects.requireNonNull(issuedBarcode, "Issued barcode is required");
            Objects.requireNonNull(fulfilledAtUtc, "UTC timestamp is required");
        }
    }

    record Cancelled(String reason, Instant cancelledAtUtc) implements RequestStatus {
        public Cancelled {
            Objects.requireNonNull(reason, "Cancellation reason is required");
            Objects.requireNonNull(cancelledAtUtc, "UTC timestamp is required");
        }
    }

    default boolean isOpen() {
        return switch (this) {
            case Pending p -> true;
            case Fulfilled f -> false;
            case Cancelled c -> false;
        };
    }

    default String displayLabel() {
        return switch (this) {
            case Pending p -> "PENDING";
            case Fulfilled f -> "FULFILLED [" + f.issuedBarcode() + "]";
            case Cancelled c -> "CANCELLED (" + c.reason() + ")";
        };
    }
}