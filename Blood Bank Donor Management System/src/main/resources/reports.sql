-- [CONCEPT: SQL Schema & Queries] Defines or exercises normalized, constrained, and indexed blood-bank data.
-- ============================================================================
-- Blood Bank & Donor Management System (JFS-18) - 5 Business Reports
-- Demonstrates INNER/LEFT JOIN + GROUP BY + HAVING across Core DB Entities
-- NFR Compliance: NFR-03, NFR-04, NFR-06, NFR-11
-- ============================================================================

-- ----------------------------------------------------------------------------
-- REPORT 1 [FR2 / FR8]: High-Contribution Repeat Donors Report
-- Business Purpose: Identify eligible/active donors who have contributed
--                   at least 2 blood units across collections for donor
--                   recognition and retention outreach (no raw phone PII).
-- Tables Joined: donors INNER JOIN blood_units
-- ----------------------------------------------------------------------------
-- REPORT 1 [FR2 / FR8]: High-Contribution Eligible Repeat Donors Report (Zero Raw PII)
SELECT
    d.donor_id,
    d.blood_group,
    d.eligible,
    COUNT(bu.barcode) AS total_units_donated,
    MAX(bu.collection_date) AS latest_collection_date
FROM donors d
         INNER JOIN blood_units bu
                    ON d.donor_id = bu.donor_id
WHERE
    d.eligible = TRUE
GROUP BY
    d.donor_id,
    d.blood_group,
    d.eligible
HAVING
    COUNT(bu.barcode) >= 2
ORDER BY
    total_units_donated DESC,
    latest_collection_date DESC;

-- ----------------------------------------------------------------------------
-- REPORT 2 [FR2 / FR3]: Donation Camp Collection Yield & Utilization Report
-- Business Purpose: Evaluate completed/active blood donation camps that
--                   collected 2 or more units, comparing available vs.
--                   issued inventory yield per camp.
-- Tables Joined: donation_camps INNER JOIN blood_units
-- ----------------------------------------------------------------------------
SELECT
    dc.camp_id,
    dc.camp_name,
    dc.camp_date,
    dc.target_units,
    COUNT(bu.barcode) AS units_collected,
    SUM(CASE WHEN bu.status = 'AVAILABLE' THEN 1 ELSE 0 END) AS units_in_stock,
    SUM(CASE WHEN bu.status = 'ISSUED' THEN 1 ELSE 0 END) AS units_issued,
    ROUND((COUNT(bu.barcode)::DECIMAL / dc.target_units) * 100, 2) AS target_attainment_pct
FROM donation_camps dc
         INNER JOIN blood_units bu
                    ON dc.camp_id = bu.camp_id
WHERE
    dc.status IN ('COMPLETED', 'ACTIVE')
GROUP BY
    dc.camp_id,
    dc.camp_name,
    dc.camp_date,
    dc.target_units
HAVING
    COUNT(bu.barcode) >= 2
ORDER BY
    units_collected DESC,
    dc.camp_date DESC;


-- ----------------------------------------------------------------------------
-- REPORT 3 [FR4 / FR6]: Hospital Dispatch Volume & Processing Fee Billing Report
-- Business Purpose: Summarize fulfilled hospital blood requests and total
--                   cross-match/processing fees (DECIMAL 12,2) for partner
--                   hospitals with total billing >= 2500.00.
-- Tables Joined: blood_requests INNER JOIN unit_issuances INNER JOIN blood_units
-- ----------------------------------------------------------------------------
SELECT
    br.hospital_name,
    bu.component_type,
    COUNT(ui.issuance_id) AS total_units_dispatched,
    SUM(ui.processing_fee) AS total_processing_fees,
    MIN(ui.issued_at_utc) AS first_dispatch_utc,
    MAX(ui.issued_at_utc) AS latest_dispatch_utc
FROM blood_requests br
         INNER JOIN unit_issuances ui
                    ON br.request_id = ui.request_id
         INNER JOIN blood_units bu
                    ON ui.unit_barcode = bu.barcode
GROUP BY
    br.hospital_name,
    bu.component_type
HAVING
    SUM(ui.processing_fee) >= 2500.00
ORDER BY
    total_processing_fees DESC,
    total_units_dispatched DESC;


-- ----------------------------------------------------------------------------
-- REPORT 4 [FR4 / FR5 / FR8]: Unfulfilled Demand vs. Available Stock Deficit Report
-- Business Purpose: Identify blood groups and component types with open
--                   (PENDING) hospital demand where total requested units
--                   exceed currently available inventory (deficit > 0).
-- Tables Joined: blood_requests LEFT JOIN blood_units
-- ----------------------------------------------------------------------------
-- REPORT 4 [FR4 / FR5 / FR8]: Unfulfilled Demand vs. Available Stock Deficit Report (CTE Pre-Aggregated)
WITH demand_by_type AS (
    SELECT
        blood_group,
        component_type,
        COUNT(request_id) AS open_request_count,
        SUM(units_required - units_fulfilled) AS pending_units_needed
    FROM blood_requests
    WHERE status = 'PENDING'
    GROUP BY blood_group, component_type
),
     stock_by_type AS (
         SELECT
             blood_group,
             component_type,
             COUNT(barcode) AS available_units_in_stock
         FROM blood_units
         WHERE status = 'AVAILABLE'
         GROUP BY blood_group, component_type
     )
SELECT
    d.blood_group,
    d.component_type,
    d.open_request_count,
    d.pending_units_needed,
    COALESCE(s.available_units_in_stock, 0) AS available_units_in_stock,
    (d.pending_units_needed - COALESCE(s.available_units_in_stock, 0)) AS net_unit_deficit
FROM demand_by_type d
         LEFT JOIN stock_by_type s
                   ON d.blood_group = s.blood_group
                       AND d.component_type = s.component_type
GROUP BY
    d.blood_group,
    d.component_type,
    d.open_request_count,
    d.pending_units_needed,
    s.available_units_in_stock
HAVING
    d.pending_units_needed > COALESCE(s.available_units_in_stock, 0)
ORDER BY
    net_unit_deficit DESC,
    d.open_request_count DESC;


-- ----------------------------------------------------------------------------
-- REPORT 5 [FR6 / FR9]: Staff Operational Dispatch & Broadcast Audit Report
-- Business Purpose: Audit blood bank staff members who have authorized 3 or
--                   more blood bag issuances, showing total revenue processed
--                   and distinct hospitals served.
-- Tables Joined: app_users INNER JOIN unit_issuances INNER JOIN blood_requests
-- ----------------------------------------------------------------------------
SELECT
    u.id AS staff_user_id,
    u.username AS staff_username,
    u.role,
    COUNT(ui.issuance_id) AS issuances_authorized,
    COUNT(DISTINCT br.hospital_name) AS hospitals_served,
    SUM(ui.processing_fee) AS total_fees_authorized
FROM app_users u
         INNER JOIN unit_issuances ui
                    ON u.id = ui.issued_by_staff_id
         INNER JOIN blood_requests br
                    ON ui.request_id = br.request_id
WHERE
    u.role IN ('STAFF', 'ADMIN')
GROUP BY
    u.id,
    u.username,
    u.role
HAVING
    COUNT(ui.issuance_id) >= 3
ORDER BY
    issuances_authorized DESC,
    total_fees_authorized DESC;