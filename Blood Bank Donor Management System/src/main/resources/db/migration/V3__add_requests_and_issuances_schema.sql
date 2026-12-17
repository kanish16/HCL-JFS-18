-- [CONCEPT: 3NF, Constraints & Status Domains] Request rows store one request with NOT NULL, CHECK, and key constraints.
CREATE TABLE IF NOT EXISTS blood_requests (
                                              request_id          VARCHAR(20) PRIMARY KEY,
    hospital_name       VARCHAR(120) NOT NULL,
    blood_group         VARCHAR(5) NOT NULL CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
    component_type      VARCHAR(20) NOT NULL CHECK (component_type IN ('PRBC', 'PLATELETS', 'FFP')),
    units_required      INT NOT NULL CHECK (units_required BETWEEN 1 AND 20),
    urgency             VARCHAR(15) NOT NULL CHECK (urgency IN ('STAT', 'URGENT', 'ROUTINE')),
    status              VARCHAR(20) NOT NULL CHECK (status IN ('OPEN', 'FULFILLED', 'CANCELLED')),
    version             BIGINT NOT NULL DEFAULT 0,
    created_at_utc      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- [CONCEPT: Foreign Keys & Uniqueness] Issuance links one request and one uniquely claimed blood unit.
CREATE TABLE IF NOT EXISTS unit_issuances (
                                              issuance_id         VARCHAR(20) PRIMARY KEY,
    request_id          VARCHAR(20) NOT NULL REFERENCES blood_requests(request_id) ON DELETE RESTRICT,
    unit_barcode        VARCHAR(20) NOT NULL UNIQUE REFERENCES blood_units(barcode) ON DELETE RESTRICT,
    processing_fee      NUMERIC(10, 2) NOT NULL CHECK (processing_fee >= 0.00),
    issued_at_utc       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- [CONCEPT: Composite Index] Supports filtering request status and urgency in request-creation time order.
CREATE INDEX IF NOT EXISTS idx_blood_requests_status_urgency ON blood_requests (status, urgency, created_at_utc);

INSERT INTO blood_requests (request_id, hospital_name, blood_group, component_type, units_required, urgency, status)
VALUES
    ('REQ-3001', 'Apollo Specialty Hospital', 'B+', 'PRBC', 1, 'STAT', 'OPEN'),
    ('REQ-3002', 'KMCH Coimbatore', 'O-', 'PRBC', 2, 'URGENT', 'OPEN')
    ON CONFLICT (request_id) DO NOTHING;