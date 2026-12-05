-- ============================================================================
-- Blood Bank & Donor Management System (JFS-18)
-- Critical Concurrency-Sensitive Transaction (FR6: Issue Unit Against Request)
-- & Explicit Rollback Demonstration (NFR-05, NFR-06, NFR-11)
-- ============================================================================

-- ============================================================================
-- PART 1: ATOMIC MULTI-TABLE UNIT ISSUANCE TRANSACTION (COMMIT PATH)
-- Scenario: Staff 'USR-1003' issues available O- PRBC unit 'UNT-5005'
--           against open STAT request 'REQ-7013' with processing fee 1450.00.
-- Concurrency Control (NFR-05):
--   1. Optimistic version check (WHERE barcode = 'UNT-5005' AND status = 'AVAILABLE' AND version = 0)
--   2. UNIQUE constraint on unit_issuances(unit_barcode)
--   3. CHECK constraint chk_request_fulfillment_bounds (units_fulfilled <= units_required)
-- ============================================================================
BEGIN;

-- Step 1: Claim the AVAILABLE blood unit with optimistic version check (NFR-05)
UPDATE blood_units
SET status  = 'ISSUED',
    version = version + 1
WHERE barcode = 'UNT-5005'
  AND status  = 'AVAILABLE'
  AND version = 0;

-- Step 2: Increment fulfilled count on the open hospital request with optimistic version check
UPDATE blood_requests
SET units_fulfilled = units_fulfilled + 1,
    status          = CASE
                          WHEN (units_fulfilled + 1) >= units_required THEN 'FULFILLED'
                          ELSE 'PENDING'
        END,
    version         = version + 1
WHERE request_id = 'REQ-7013'
  AND status     = 'PENDING'
  AND version    = 0;

-- Step 3: Insert immutable dispatch & billing record (DECIMAL(12,2) fee in UTC - NFR-06)
INSERT INTO unit_issuances (
    issuance_id,
    request_id,
    unit_barcode,
    issued_by_staff_id,
    processing_fee,
    issued_at_utc
) VALUES (
             'ISS-8021',
             'REQ-7013',
             'UNT-5005',
             'USR-1003',
             1450.00,
             CURRENT_TIMESTAMP
         );

-- Step 4: Write structured operational audit trail without raw PII (NFR-11)
INSERT INTO audit_logs (
    audit_id,
    correlation_id,
    actor_user_id,
    action_type,
    target_entity_type,
    target_entity_id,
    occurred_at_utc
) VALUES (
             'AUD-9103',
             'tx-iss-8021',
             'USR-1003',
             'UNIT_ISSUED',
             'BLOOD_UNIT',
             'UNT-5005',
             CURRENT_TIMESTAMP
         );

COMMIT;


-- ============================================================================
-- PART 2: EXPLICIT ROLLBACK DEMONSTRATION (FAILURE / RACE CONDITION PATH)
-- Scenario: A second concurrent staff session attempts to issue 'UNT-5001'
--           against 'REQ-7006', updates the unit and request, and then hits
--           a constraint/business violation (e.g., duplicate barcode issuance or
--           negative processing fee) before COMMIT.
-- Result:   ROLLBACK reverts Step 1 and Step 2 completely so 'UNT-5001' stays
--           'AVAILABLE' (version = 0) and 'REQ-7006' stays 'PENDING' (units_fulfilled = 0).
-- ============================================================================
BEGIN;

-- Step 1 (Tentative): Mark UNT-5001 as ISSUED inside uncommitted transaction
UPDATE blood_units
SET status  = 'ISSUED',
    version = version + 1
WHERE barcode = 'UNT-5001'
  AND status  = 'AVAILABLE'
  AND version = 0;

-- Step 2 (Tentative): Increment REQ-7006 fulfilled units inside uncommitted transaction
UPDATE blood_requests
SET units_fulfilled = units_fulfilled + 1,
    version         = version + 1
WHERE request_id = 'REQ-7006'
  AND status     = 'PENDING'
  AND version    = 0;

-- Step 3 (Simulated Failure): Attempting to insert a duplicate issuance or violate
-- chk_issuance_fee_non_negative triggers an error and aborts the transaction:
-- INSERT INTO unit_issuances (issuance_id, request_id, unit_barcode, issued_by_staff_id, processing_fee)
-- VALUES ('ISS-FAIL', 'REQ-7006', 'UNT-5003', 'USR-1003', -100.00);

-- Explicit Rollback restores all modified tables to their pre-transaction state:
ROLLBACK;

-- Verification Query (Confirms UNT-5001 is still AVAILABLE at version 0 and REQ-7006 has 0 fulfilled):
SELECT
    bu.barcode,
    bu.status AS unit_status,
    bu.version AS unit_version,
    br.request_id,
    br.units_fulfilled,
    br.status AS request_status,
    br.version AS request_version
FROM blood_units bu
         CROSS JOIN blood_requests br
WHERE bu.barcode = 'UNT-5001'
  AND br.request_id = 'REQ-7006';