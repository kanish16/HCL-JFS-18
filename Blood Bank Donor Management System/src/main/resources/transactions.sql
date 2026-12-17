-- [CONCEPT: SQL Schema & Queries] Defines or exercises normalized, constrained, and indexed blood-bank data.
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
-- ============================================================================
-- PART 1: ATOMIC MULTI-TABLE UNIT ISSUANCE WITH OPTIMISTIC ROW-COUNT GUARD
-- ============================================================================
DO $$
DECLARE
v_rows_updated INT;
BEGIN
UPDATE blood_units
SET status  = 'ISSUED',
    version = version + 1
WHERE barcode = 'UNT-5005'
  AND status  = 'AVAILABLE'
  AND version = 0;

GET DIAGNOSTICS v_rows_updated = ROW_COUNT;
IF v_rows_updated <> 1 THEN
        RAISE EXCEPTION 'Optimistic lock conflict on blood_units UNT-5005 (rows=%)', v_rows_updated;
END IF;

UPDATE blood_requests
SET units_fulfilled = units_fulfilled + 1,
    status          = CASE WHEN (units_fulfilled + 1) >= units_required THEN 'FULFILLED' ELSE 'PENDING' END,
    version         = version + 1
WHERE request_id = 'REQ-7013'
  AND status     = 'PENDING'
  AND version    = 0;

GET DIAGNOSTICS v_rows_updated = ROW_COUNT;
IF v_rows_updated <> 1 THEN
        RAISE EXCEPTION 'Optimistic lock conflict on blood_requests REQ-7013 (rows=%)', v_rows_updated;
END IF;

INSERT INTO unit_issuances (issuance_id, request_id, unit_barcode, issued_by_staff_id, processing_fee, issued_at_utc)
VALUES ('ISS-8021', 'REQ-7013', 'UNT-5005', 'USR-1003', 1450.00, CURRENT_TIMESTAMP);

INSERT INTO audit_logs (audit_id, correlation_id, actor_user_id, action_type, target_entity_type, target_entity_id, occurred_at_utc)
VALUES ('AUD-9103', 'tx-iss-8021', 'USR-1003', 'UNIT_ISSUED', 'BLOOD_UNIT', 'UNT-5005', CURRENT_TIMESTAMP);
END $$;
-- ============================================================================
-- PART 2: EXPLICIT ROLLBACK DEMONSTRATION (FAILURE / RACE CONDITION PATH)
-- Scenario: A second concurrent staff session attempts to issue 'UNT-5001'
--           against 'REQ-7006', updates the unit and request, and then hits
--           a constraint/business violation (e.g., duplicate barcode issuance or
--           negative processing fee) before COMMIT.
-- Result:   ROLLBACK reverts Step 1 and Step 2 completely so 'UNT-5001' stays
--           'AVAILABLE' (version = 0) and 'REQ-7006' stays 'PENDING' (units_fulfilled = 0).
-- ============================================================================
-- ============================================================================
-- PART 2: AUTHENTIC CONSTRAINT-FAILURE ROLLBACK DEMONSTRATION
-- ============================================================================
DO $$
BEGIN
UPDATE blood_units
SET status = 'ISSUED', version = version + 1
WHERE barcode = 'UNT-5001' AND status = 'AVAILABLE' AND version = 0;

UPDATE blood_requests
SET units_fulfilled = units_fulfilled + 1, version = version + 1
WHERE request_id = 'REQ-7006' AND status = 'PENDING' AND version = 0;

-- Deliberate violation of chk_issuance_fee_non_negative (-100.00 < 0.00) aborts the block and rolls back both UPDATEs
INSERT INTO unit_issuances (issuance_id, request_id, unit_barcode, issued_by_staff_id, processing_fee)
VALUES ('ISS-FAIL', 'REQ-7006', 'UNT-5001', 'USR-1003', -100.00);
EXCEPTION
    WHEN check_violation THEN
        RAISE NOTICE 'Transaction rolled back cleanly on check_violation; UNT-5001 remains AVAILABLE.';
END $$;