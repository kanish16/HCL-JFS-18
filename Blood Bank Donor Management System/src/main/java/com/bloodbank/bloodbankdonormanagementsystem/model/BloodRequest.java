package com.bloodbank.bloodbankdonormanagementsystem.model;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
/**
 * Encapsulation: request quantity and fulfilment state are managed by domain methods.
 */

public class BloodRequest extends BaseEntity {
    private static int requestCounter = 7000;

    private final String requestId;
    private final String hospitalName;
    private final String bloodGroup;
    private final String componentType;
    private final int unitsRequired;
    private int unitsFulfilled;
    private final String urgency;
    private final Instant requestedAt;
    private RequestStatus status;
    private long version;

    public BloodRequest(String hospitalName, String bloodGroup, String componentType, int unitsRequired, String urgency) {
        super("REQ-" + (++requestCounter));
        if (hospitalName == null || hospitalName.isBlank()) {
            throw new IllegalArgumentException("Hospital name cannot be blank");
        }
        if (unitsRequired <= 0) {
            throw new IllegalArgumentException("Units required must be positive");
        }
        this.requestId = getId();
        this.hospitalName = hospitalName.trim();
        this.bloodGroup = Objects.requireNonNull(bloodGroup, "Blood group is required").trim().toUpperCase();
        this.componentType = Objects.requireNonNull(componentType, "Component type is required").trim().toUpperCase();
        this.unitsRequired = unitsRequired;
        this.unitsFulfilled = 0;
        this.urgency = Objects.requireNonNull(urgency, "Urgency is required").trim().toUpperCase();
        this.requestedAt = Instant.now(Clock.systemUTC());
        this.status = new RequestStatus.Pending();
        this.version = 0L;
    }

    public String getRequestId() { return requestId; }
    public String getHospitalName() { return hospitalName; }
    public String getBloodGroup() { return bloodGroup; }
    public String getComponentType() { return componentType; }
    public int getUnitsRequired() { return unitsRequired; }
    public int getUnitsFulfilled() { return unitsFulfilled; }
    public String getUrgency() { return urgency; }
    public Instant getRequestedAt() { return requestedAt; }
    public RequestStatus getStatus() { return status; }
    public long getVersion() { return version; }

    public void setUnitsFulfilled(int unitsFulfilled) {
        if (unitsFulfilled < 0 || unitsFulfilled > this.unitsRequired) {
            throw new IllegalArgumentException("Fulfilled units must be between 0 and " + this.unitsRequired);
        }
        this.unitsFulfilled = unitsFulfilled;
    }

    public void setStatus(RequestStatus status) {
        this.status = Objects.requireNonNull(status, "RequestStatus cannot be null");
    }

    public void incrementVersion() {
        this.version++;
    }

    public void setVersion(long version) {
        if (version < 0) {
            throw new IllegalArgumentException("Version cannot be negative");
        }
        this.version = version;
    }
}