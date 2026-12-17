-- [CONCEPT: SQL Schema & Queries] Defines or exercises normalized, constrained, and indexed blood-bank data.
-- ============================================================================
-- Blood Bank & Donor Management System (JFS-18) - Relational Database Schema
-- Target RDBMS: PostgreSQL 16+ (ANSI SQL compatible)
-- Includes: Business-Rule Constraints, 2 Justified Indexes, 1 Reporting View
-- NFR Compliance: NFR-01, NFR-02, NFR-03, NFR-04, NFR-05, NFR-06, NFR-11
-- ============================================================================

-- 1. APP_USERS (RBAC & Authentication - NFR-01, NFR-02)
CREATE TABLE IF NOT EXISTS app_users (
                                         id              VARCHAR(36)  PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password_hash   VARCHAR(60)  NOT NULL,
    role            VARCHAR(20)  NOT NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at_utc  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at_utc  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_user_role_valid
    CHECK (role IN ('ADMIN', 'STAFF', 'HOSPITAL', 'DONOR')),
    CONSTRAINT chk_user_bcrypt_hash_length
    CHECK (LENGTH(password_hash) = 60),
    CONSTRAINT chk_user_email_format
    CHECK (POSITION('@' IN email) > 1)
    );

-- 2. DONORS (Donor Registry & Medical Eligibility Rules - NFR-03, NFR-05, NFR-06)
CREATE TABLE IF NOT EXISTS donors (
                                      donor_id            VARCHAR(36)  PRIMARY KEY,
    user_id             VARCHAR(36)  UNIQUE REFERENCES app_users(id) ON DELETE SET NULL,
    full_name           VARCHAR(100) NOT NULL,
    age                 INT          NOT NULL,
    weight_kg           DECIMAL(5,2) NOT NULL,
    blood_group         VARCHAR(5)   NOT NULL,
    phone               VARCHAR(15)  NOT NULL,
    last_donation_date  DATE,
    eligible            BOOLEAN      NOT NULL DEFAULT TRUE,
    version             BIGINT       NOT NULL DEFAULT 0,
    created_at_utc      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Business Rule BR-01: Donor age must be between 18 and 65 inclusive
    CONSTRAINT chk_donor_age_range
    CHECK (age BETWEEN 18 AND 65),
    -- Business Rule BR-02: Minimum donor weight must be >= 45.00 kg
    CONSTRAINT chk_donor_min_weight
    CHECK (weight_kg >= 45.00),
    -- Business Rule BR-03: Valid ABO/Rh blood group classification
    CONSTRAINT chk_donor_blood_group
    CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
    -- Business Rule BR-04: Phone number must be 10 to 15 numeric digits
    CONSTRAINT chk_donor_phone_format
    CHECK (phone ~ '^[0-9]{10,15}$')
    );

-- 3. DONATION_CAMPS (Mobile & Institutional Blood Drives - NFR-06)
CREATE TABLE IF NOT EXISTS donation_camps (
                                              camp_id             VARCHAR(36)  PRIMARY KEY,
    organizer_user_id   VARCHAR(36)  NOT NULL REFERENCES app_users(id),
    camp_name           VARCHAR(120) NOT NULL,
    venue_address       VARCHAR(200) NOT NULL,
    camp_date           DATE         NOT NULL,
    start_time          TIME         NOT NULL,
    end_time            TIME         NOT NULL,
    target_units        INT          NOT NULL,
    status              VARCHAR(20)  NOT NULL,
    created_at_utc      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_camp_target_positive
    CHECK (target_units > 0),
    CONSTRAINT chk_camp_status_valid
    CHECK (status IN ('SCHEDULED', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    -- Business Rule BR-05: Camp end time must strictly follow start time
    CONSTRAINT chk_camp_time_window
    CHECK (end_time > start_time)
    );

-- 4. BLOOD_UNITS (Inventory & Component Shelf-Life Rules - NFR-04, NFR-05, NFR-06)
CREATE TABLE IF NOT EXISTS blood_units (
                                           barcode             VARCHAR(36)  PRIMARY KEY,
    donor_id            VARCHAR(36)  NOT NULL REFERENCES donors(donor_id),
    camp_id             VARCHAR(36)  REFERENCES donation_camps(camp_id) ON DELETE SET NULL,
    blood_group         VARCHAR(5)   NOT NULL,
    component_type      VARCHAR(20)  NOT NULL,
    collection_date     DATE         NOT NULL,
    expiry_date         DATE         NOT NULL,
    status              VARCHAR(20)  NOT NULL,
    version             BIGINT       NOT NULL DEFAULT 0,
    created_at_utc      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_unit_blood_group
    CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
    CONSTRAINT chk_unit_component_type
    CHECK (component_type IN ('WHOLE_BLOOD', 'PRBC', 'PLATELETS', 'FFP')),
    CONSTRAINT chk_unit_status_valid
    CHECK (status IN ('AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED')),
    -- Business Rule BR-06: Expiry date must be >= collection_date and <= 365 days (FFP max)
    CONSTRAINT chk_unit_shelf_life_window
    CHECK (expiry_date >= collection_date AND (expiry_date - collection_date) <= 365)
    );

-- 5. BLOOD_REQUESTS (Hospital Triage & Fulfillment Bounds - NFR-03, NFR-04, NFR-05, NFR-06)
CREATE TABLE IF NOT EXISTS blood_requests (
                                              request_id              VARCHAR(36)  PRIMARY KEY,
    requested_by_user_id    VARCHAR(36)  NOT NULL REFERENCES app_users(id),
    hospital_name           VARCHAR(120) NOT NULL,
    blood_group             VARCHAR(5)   NOT NULL,
    component_type          VARCHAR(20)  NOT NULL,
    units_required          INT          NOT NULL,
    units_fulfilled         INT          NOT NULL DEFAULT 0,
    urgency                 VARCHAR(15)  NOT NULL,
    status                  VARCHAR(20)  NOT NULL,
    requested_at_utc        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    required_by_utc         TIMESTAMPTZ,
    version                 BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT chk_request_blood_group
    CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
    CONSTRAINT chk_request_component_type
    CHECK (component_type IN ('WHOLE_BLOOD', 'PRBC', 'PLATELETS', 'FFP')),
    CONSTRAINT chk_request_urgency_valid
    CHECK (urgency IN ('STAT', 'URGENT', 'ROUTINE')),
    CONSTRAINT chk_request_status_valid
    CHECK (status IN ('PENDING', 'FULFILLED', 'CANCELLED')),
    -- Business Rule BR-07: Fulfilled units cannot be negative or exceed requested units (NFR-05)
    CONSTRAINT chk_request_fulfillment_bounds
    CHECK (units_required > 0 AND units_fulfilled >= 0 AND units_fulfilled <= units_required),
    -- Business Rule BR-08: Required-by deadline must not precede request creation timestamp (NFR-06)
    CONSTRAINT chk_request_due_after_created
    CHECK (required_by_utc IS NULL OR required_by_utc >= requested_at_utc)
    );

-- 6. UNIT_ISSUANCES (Bag Dispatch & Processing Fees - NFR-05, NFR-06)
CREATE TABLE IF NOT EXISTS unit_issuances (
                                              issuance_id         VARCHAR(36)   PRIMARY KEY,
    request_id          VARCHAR(36)   NOT NULL REFERENCES blood_requests(request_id),
    unit_barcode        VARCHAR(36)   NOT NULL UNIQUE REFERENCES blood_units(barcode),
    issued_by_staff_id  VARCHAR(36)   NOT NULL REFERENCES app_users(id),
    processing_fee      DECIMAL(12,2) NOT NULL,
    issued_at_utc       TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Business Rule BR-09: Processing fee must be non-negative DECIMAL(12,2) (NFR-06)
    CONSTRAINT chk_issuance_fee_non_negative
    CHECK (processing_fee >= 0.00)
    );

-- 7. NOTIFICATION_LOGS (Async Broadcast Audit without PII - NFR-06, NFR-11)
CREATE TABLE IF NOT EXISTS notification_logs (
                                                 notification_id     VARCHAR(36)  PRIMARY KEY,
    correlation_id      VARCHAR(36)  NOT NULL,
    request_id          VARCHAR(36)  NOT NULL REFERENCES blood_requests(request_id),
    donor_id            VARCHAR(36)  NOT NULL REFERENCES donors(donor_id),
    masked_recipient    VARCHAR(15)  NOT NULL,
    delivery_status     VARCHAR(15)  NOT NULL,
    failure_reason      VARCHAR(255),
    processed_at_utc    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Business Rule BR-10: Fallback requires failure_reason; PII masked as ****** + 4 digits
    CONSTRAINT chk_notification_status_and_reason
    CHECK (
(delivery_status = 'DELIVERED') OR
(delivery_status = 'FALLBACK' AND failure_reason IS NOT NULL AND LENGTH(TRIM(failure_reason)) > 0)
    ),
    CONSTRAINT chk_notification_masked_pii
    CHECK (masked_recipient ~ '^\*{6}[0-9]{4}$')
    );

-- 8. AUDIT_LOGS (Security & Operational Traceability - NFR-06, NFR-11)
CREATE TABLE IF NOT EXISTS audit_logs (
                                          audit_id            VARCHAR(36)  PRIMARY KEY,
    correlation_id      VARCHAR(36)  NOT NULL,
    actor_user_id       VARCHAR(36)  REFERENCES app_users(id) ON DELETE SET NULL,
    action_type         VARCHAR(50)  NOT NULL,
    target_entity_type  VARCHAR(40)  NOT NULL,
    target_entity_id    VARCHAR(36)  NOT NULL,
    occurred_at_utc     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- ============================================================================
-- 2 JUSTIFIED PERFORMANCE INDEXES (NFR-04: p95 < 500 ms at 10k+ seeded rows)
-- ============================================================================

-- JUSTIFIED INDEX 1: Partial Composite FEFO Inventory Index
-- Justification:
--   1. Workload: FR3 (Expiry Report), FR5 (Suggest Compatible Units), and FR7 (3-Day Expiry Alerts)
--      constantly filter WHERE status = 'AVAILABLE' AND component_type = ? AND blood_group IN (...)
--      and sort by expiry_date ASC (First-Expired, First-Out).
--   2. Selectivity & Size: Over time, 85%+ of blood_units transition to ISSUED or EXPIRED.
--      Using a partial index (WHERE status = 'AVAILABLE') keeps the B-tree compact in RAM and
--      eliminates the filesort step on expiry_date.
CREATE INDEX IF NOT EXISTS idx_blood_units_fefo_available
    ON blood_units (component_type, blood_group, expiry_date ASC)
    WHERE status = 'AVAILABLE';

-- JUSTIFIED INDEX 2: Partial Composite Emergency Triage Index
-- Justification:
--   1. Workload: FR4/FR8 hospital triage dashboards and SLA monitors query open requests
--      (WHERE status = 'PENDING') ordered by clinical urgency (STAT -> URGENT -> ROUTINE)
--      and arrival timestamp (requested_at_utc ASC).
--   2. Selectivity & Size: Completed/cancelled historical requests grow unboundedly; indexing
--      only active PENDING rows guarantees sub-millisecond triage scans even past 10k+ rows.
CREATE INDEX IF NOT EXISTS idx_blood_requests_open_triage
    ON blood_requests (urgency, requested_at_utc ASC, blood_group)
    WHERE status = 'PENDING';

CREATE INDEX IF NOT EXISTS idx_notification_logs_correlation
    ON notification_logs (correlation_id);

CREATE INDEX IF NOT EXISTS idx_audit_logs_correlation
    ON audit_logs (correlation_id, occurred_at_utc);

-- ============================================================================
-- 1 REPORTING VIEW (FR3 / FR7 / FR8 / NFR-11 Privacy-Safe Inventory View)
-- ============================================================================

-- REPORTING VIEW: vw_fefo_inventory_summary
-- Purpose: Provides real-time FEFO-ordered inventory visibility with remaining
--          shelf life and expiry risk tiering across blood_units, donors, and
--          donation_camps while excluding raw donor PII (phone numbers).

-- Privacy-safe FEFO inventory view (excludes donor_id and phone PII)
CREATE OR REPLACE VIEW vw_fefo_inventory_summary AS
SELECT
    bu.barcode,
    bu.blood_group,
    bu.component_type,
    bu.status AS unit_status,
    bu.collection_date,
    bu.expiry_date,
    (bu.expiry_date - CURRENT_DATE) AS days_until_expiry,
    CASE
        WHEN bu.expiry_date < CURRENT_DATE THEN 'EXPIRED'
        WHEN (bu.expiry_date - CURRENT_DATE) <= 3 THEN 'CRITICAL_3_DAYS'
        WHEN (bu.expiry_date - CURRENT_DATE) <= 7 THEN 'WARNING_7_DAYS'
        ELSE 'HEALTHY'
        END AS expiry_risk_tier,
    d.eligible AS donor_currently_eligible,
    COALESCE(dc.camp_name, 'IN-HOUSE BLOOD BANK') AS collection_source
FROM blood_units bu
         INNER JOIN donors d
                    ON bu.donor_id = d.donor_id
         LEFT JOIN donation_camps dc
                   ON bu.camp_id = dc.camp_id;