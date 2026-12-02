-- ============================================================================
-- Blood Bank & Donor Management System (JFS-18) - Relational Database Schema
-- Target RDBMS: PostgreSQL 16+ (ANSI SQL compatible)
-- NFR Compliance: NFR-01, NFR-02, NFR-03, NFR-04, NFR-05, NFR-06, NFR-11
-- ============================================================================

-- 1. APP_USERS (RBAC & Authentication - NFR-01, NFR-02)
CREATE TABLE IF NOT EXISTS app_users (
                                         id              VARCHAR(36) PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password_hash   VARCHAR(60)  NOT NULL, -- BCrypt 60-char hash (NFR-02)
    role            VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'STAFF', 'HOSPITAL', 'DONOR')),
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at_utc  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at_utc  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- 2. DONORS (Donor Registry & Eligibility - NFR-03, NFR-05, NFR-06)
CREATE TABLE IF NOT EXISTS donors (
                                      donor_id            VARCHAR(36)  PRIMARY KEY,
    user_id             VARCHAR(36)  UNIQUE REFERENCES app_users(id) ON DELETE SET NULL,
    full_name           VARCHAR(100) NOT NULL,
    age                 INT          NOT NULL CHECK (age BETWEEN 18 AND 65),
    weight_kg           DECIMAL(5,2) NOT NULL CHECK (weight_kg >= 45.00),
    blood_group         VARCHAR(5)   NOT NULL CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
    phone               VARCHAR(15)  NOT NULL,
    last_donation_date  DATE,
    eligible            BOOLEAN      NOT NULL DEFAULT TRUE,
    version             BIGINT       NOT NULL DEFAULT 0, -- Optimistic locking @Version (NFR-05)
    created_at_utc      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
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
    target_units        INT          NOT NULL CHECK (target_units > 0),
    status              VARCHAR(20)  NOT NULL CHECK (status IN ('SCHEDULED', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    created_at_utc      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_camp_time_window CHECK (end_time > start_time)
    );

-- 4. BLOOD_UNITS (Inventory & FEFO Shelf-Life Tracking - NFR-04, NFR-05, NFR-06)
CREATE TABLE IF NOT EXISTS blood_units (
                                           barcode             VARCHAR(36)  PRIMARY KEY,
    donor_id            VARCHAR(36)  NOT NULL REFERENCES donors(donor_id),
    camp_id             VARCHAR(36)  REFERENCES donation_camps(camp_id) ON DELETE SET NULL,
    blood_group         VARCHAR(5)   NOT NULL CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
    component_type      VARCHAR(20)  NOT NULL CHECK (component_type IN ('WHOLE_BLOOD', 'PRBC', 'PLATELETS', 'FFP')),
    collection_date     DATE         NOT NULL,
    expiry_date         DATE         NOT NULL,
    status              VARCHAR(20)  NOT NULL CHECK (status IN ('AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED')),
    version             BIGINT       NOT NULL DEFAULT 0, -- Optimistic locking @Version (NFR-05)
    created_at_utc      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_unit_expiry_after_collection CHECK (expiry_date >= collection_date)
    );

-- 5. BLOOD_REQUESTS (Hospital Triage & Demand - NFR-03, NFR-04, NFR-05, NFR-06)
CREATE TABLE IF NOT EXISTS blood_requests (
                                              request_id              VARCHAR(36)  PRIMARY KEY,
    requested_by_user_id    VARCHAR(36)  NOT NULL REFERENCES app_users(id),
    hospital_name           VARCHAR(120) NOT NULL,
    blood_group             VARCHAR(5)   NOT NULL CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
    component_type          VARCHAR(20)  NOT NULL CHECK (component_type IN ('WHOLE_BLOOD', 'PRBC', 'PLATELETS', 'FFP')),
    units_required          INT          NOT NULL CHECK (units_required > 0),
    units_fulfilled         INT          NOT NULL DEFAULT 0 CHECK (units_fulfilled >= 0),
    urgency                 VARCHAR(15)  NOT NULL CHECK (urgency IN ('STAT', 'URGENT', 'ROUTINE')),
    status                  VARCHAR(20)  NOT NULL CHECK (status IN ('PENDING', 'FULFILLED', 'CANCELLED')),
    requested_at_utc        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    required_by_utc         TIMESTAMPTZ,
    version                 BIGINT       NOT NULL DEFAULT 0 -- Optimistic locking @Version (NFR-05)
    );

-- 6. UNIT_ISSUANCES (Bag Dispatch & Processing Fees - NFR-05, NFR-06)
CREATE TABLE IF NOT EXISTS unit_issuances (
                                              issuance_id         VARCHAR(36)   PRIMARY KEY,
    request_id          VARCHAR(36)   NOT NULL REFERENCES blood_requests(request_id),
    unit_barcode        VARCHAR(36)   NOT NULL UNIQUE REFERENCES blood_units(barcode), -- Prevents double-issue (NFR-05)
    issued_by_staff_id  VARCHAR(36)   NOT NULL REFERENCES app_users(id),
    processing_fee      DECIMAL(12,2) NOT NULL CHECK (processing_fee >= 0.00), -- BigDecimal DECIMAL(12,2) (NFR-06)
    issued_at_utc       TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- 7. NOTIFICATION_LOGS (Async Broadcast Audit without PII - NFR-06, NFR-11)
CREATE TABLE IF NOT EXISTS notification_logs (
                                                 notification_id     VARCHAR(36)  PRIMARY KEY,
    correlation_id      VARCHAR(36)  NOT NULL,
    request_id          VARCHAR(36)  NOT NULL REFERENCES blood_requests(request_id),
    donor_id            VARCHAR(36)  NOT NULL REFERENCES donors(donor_id),
    masked_recipient    VARCHAR(15)  NOT NULL, -- Masked phone e.g. ******3210 (No PII NFR-11)
    delivery_status     VARCHAR(15)  NOT NULL CHECK (delivery_status IN ('DELIVERED', 'FALLBACK')),
    failure_reason      VARCHAR(255),
    processed_at_utc    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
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
-- PERFORMANCE & TRIAGE INDEXES (NFR-04: p95 < 500 ms at 10k+ rows; NFR-11)
-- ============================================================================
CREATE INDEX IF NOT EXISTS idx_blood_units_fefo
    ON blood_units (status, blood_group, component_type, expiry_date);

CREATE INDEX IF NOT EXISTS idx_blood_requests_triage
    ON blood_requests (status, urgency, requested_at_utc);

CREATE INDEX IF NOT EXISTS idx_donors_blood_group_eligible
    ON donors (blood_group, eligible);

CREATE INDEX IF NOT EXISTS idx_donation_camps_date
    ON donation_camps (camp_date, status);

CREATE INDEX IF NOT EXISTS idx_notification_logs_correlation
    ON notification_logs (correlation_id);

CREATE INDEX IF NOT EXISTS idx_audit_logs_correlation
    ON audit_logs (correlation_id, occurred_at_utc);