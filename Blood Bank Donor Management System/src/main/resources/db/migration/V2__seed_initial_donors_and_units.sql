-- [CONCEPT: SQL Schema & Queries] Defines or exercises normalized, constrained, and indexed blood-bank data.
INSERT INTO donors (donor_id, full_name, age, weight_kg, blood_group, phone, last_donation_date, eligible)
VALUES
    ('DNR-1001', 'Aarav Sundaram', 29, 74.50, 'O-', '9840112233', NULL, TRUE),
    ('DNR-1002', 'Divya Lakshmi', 25, 58.00, 'A+', '9840223344', '2026-08-10', TRUE)
    ON CONFLICT (donor_id) DO NOTHING;

INSERT INTO blood_units (barcode, donor_id, blood_group, component_type, collection_date, expiry_date, status)
VALUES
    ('UNT-5001', 'DNR-1002', 'A+', 'PRBC', '2026-08-10', '2026-09-21', 'ISSUED')
    ON CONFLICT (barcode) DO NOTHING;