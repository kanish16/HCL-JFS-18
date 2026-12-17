package com.bloodbank.bloodbankdonormanagementsystem.persistence.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "blood_requests")
/**
 * JPA relationship: a request owns a lazy collection of issuance rows through @OneToMany.
 */
public class BloodRequestJpaEntity {

    @Id
    @Column(name = "request_id", length = 20, nullable = false)
    private String requestId;

    @Column(name = "hospital_name", length = 120, nullable = false)
    private String hospitalName;

    @Column(name = "blood_group", length = 5, nullable = false)
    private String bloodGroup;

    @Column(name = "component_type", length = 20, nullable = false)
    private String componentType;

    @Column(name = "units_required", nullable = false)
    private int unitsRequired;

    @Column(name = "urgency", length = 15, nullable = false)
    private String urgency;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "created_at_utc", nullable = false, updatable = false)
    private Instant createdAtUtc;

    @OneToMany(mappedBy = "bloodRequest", fetch = FetchType.LAZY)
    private List<UnitIssuanceJpaEntity> issuances = new ArrayList<>();

    protected BloodRequestJpaEntity() {
    }

    public BloodRequestJpaEntity(
            String requestId,
            String hospitalName,
            String bloodGroup,
            String componentType,
            int unitsRequired,
            String urgency,
            String status,
            Instant createdAtUtc) {
        this.requestId = requestId;
        this.hospitalName = hospitalName;
        this.bloodGroup = bloodGroup;
        this.componentType = componentType;
        this.unitsRequired = unitsRequired;
        this.urgency = urgency;
        this.status = status;
        this.createdAtUtc = createdAtUtc;
    }

    public String getRequestId() { return requestId; }
    public String getHospitalName() { return hospitalName; }
    public String getBloodGroup() { return bloodGroup; }
    public String getComponentType() { return componentType; }
    public int getUnitsRequired() { return unitsRequired; }
    public String getUrgency() { return urgency; }
    public String getStatus() { return status; }
    public Long getVersion() { return version; }
    public Instant getCreatedAtUtc() { return createdAtUtc; }

    public void updateDetails(
            String hospitalName,
            String bloodGroup,
            String componentType,
            int unitsRequired,
            String urgency) {
        this.hospitalName = hospitalName;
        this.bloodGroup = bloodGroup;
        this.componentType = componentType;
        this.unitsRequired = unitsRequired;
        this.urgency = urgency;
    }

    public void setStatus(String status) { this.status = status; }
    public List<UnitIssuanceJpaEntity> getIssuances() { return issuances; }
}