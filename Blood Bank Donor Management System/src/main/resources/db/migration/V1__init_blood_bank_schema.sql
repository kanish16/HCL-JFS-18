-- [CONCEPT: 3NF, Primary & Unique Constraints] Donors are stored once with validated scalar attributes and a unique phone.
CREATE TABLE IF NOT EXISTS donors (
                                      donor_id            VARCHAR(20) PRIMARY KEY,
    full_name           VARCHAR(100) NOT NULL,
    age                 INT NOT NULL CHECK (age BETWEEN 18 AND 65),
    weight_kg           NUMERIC(5, 2) NOT NULL CHECK (weight_kg >= 50.00),
    blood_group         VARCHAR(5) NOT NULL CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
    phone               VARCHAR(15) NOT NULL UNIQUE,
    last_donation_date  DATE NULL,
    eligible            BOOLEAN NOT NULL DEFAULT TRUE,
    version             BIGINT NOT NULL DEFAULT 0,
    created_at_utc      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at_utc      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- [CONCEPT: Foreign Key & 3NF] Blood units reference one donor and store unit-specific attributes without duplication.
CREATE TABLE IF NOT EXISTS blood_units (
                                           barcode             VARCHAR(20) PRIMARY KEY,
    donor_id            VARCHAR(20) NOT NULL REFERENCES donors(donor_id) ON DELETE RESTRICT,
    blood_group         VARCHAR(5) NOT NULL CHECK (blood_group IN ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-')),
    component_type      VARCHAR(20) NOT NULL CHECK (component_type IN ('WHOLE_BLOOD', 'PRBC', 'PLATELETS', 'FFP')),
    collection_date     DATE NOT NULL,
    expiry_date         DATE NOT NULL CHECK (expiry_date >= collection_date),
    status              VARCHAR(20) NOT NULL CHECK (status IN ('AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED')),
    version             BIGINT NOT NULL DEFAULT 0,
    created_at_utc      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- [CONCEPT: Database Indices] Indexes support frequent blood-group, donor, and FEFO inventory lookups.
CREATE INDEX IF NOT EXISTS idx_donors_blood_group ON donors (blood_group);
CREATE INDEX IF NOT EXISTS idx_blood_units_donor_id ON blood_units (donor_id);
CREATE INDEX IF NOT EXISTS idx_blood_units_fefo ON blood_units (blood_group, component_type, status, expiry_date);