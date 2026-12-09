# Day 23 — AI Validation Log (Modern Java Streams & SQL Reports)

- **Deliverable:** AI Validation Log (`AI-VALIDATION-LOG.md`) + Runnable Verification Artifacts (`StreamValidationDemo.java`, `sql_reports_validation.sql`)
- **Git Commit:** `day-23: ai-integration-modern-java`
- **Verification Criteria:** Every AI-generated output tested against a deterministic dataset of known answers, with all logical, edge-case, and dialect defects logged and corrected.

---

## Summary of Validation Results

|   #   | Category    | Requirement                                                                                                          |  AI Output Status  | Defect(s) Found During Verification                                                                                                             |
|:-----:|:------------|:---------------------------------------------------------------------------------------------------------------------|:------------------:|:------------------------------------------------------------------------------------------------------------------------------------------------|
| **1** | Java Stream | Group `AVAILABLE` blood units by `BloodGroup` and count units expiring within 7 days                                 | **Failed → Fixed** | Included `ISSUED` units and used `<= 7` without filtering already-expired units (`days < 0`)                                                    |
| **2** | Java Stream | Top 2 donors per blood group ranked by total donated volume (`ml`), excluding suspended donors                       | **Failed → Fixed** | Sorted ascending instead of descending and threw `IndexOutOfBoundsException` when a group had `< 2` donors                                      |
| **3** | Java Stream | Calculate average fulfillment turnaround (minutes) for `CRITICAL` requests fulfilled today                           | **Failed → Fixed** | `OptionalDouble.getAsDouble()` threw `NoSuchElementException` when no critical requests matched; lacked null guard on `fulfilledAt`             |
| **4** | SQL Report  | Monthly revenue & order count per category for `DELIVERED` orders only, filtering categories with revenue `>= 15000` | **Failed → Fixed** | Placed `o.order_status = 'DELIVERED'` in `WHERE` (turning `LEFT JOIN` into `INNER JOIN`) and filtered `SUM(...)` in `WHERE` instead of `HAVING` |
| **5** | SQL Report  | Top 3 customers by total spend with rank, including ties (`DENSE_RANK`)                                              | **Failed → Fixed** | Used `ROW_NUMBER()` (arbitrarily breaking ties) and attempted to filter window alias in `WHERE` (`ERROR 1054`)                                  |
| **6** | SQL Report  | Repeat-donor eligibility report: donors with `>= 2` donations whose last donation was `>= 90` days ago               | **Failed → Fixed** | Used `MIN(donation_date)` instead of `MAX(donation_date)` and `DATEDIFF(donation_date, CURDATE())` (reversed sign producing negative days)      |

---

## Part A — Java Stream Pipelines (Verified Against Known Dataset)

### Known Test Dataset (`StreamValidationDemo.java`)
- **Reference Date:** `2026-12-09`
- **Blood Units (`6` records):**
    - `U1`: `O_NEG`, `AVAILABLE`, expires `2026-12-12` (+3 days — **matches**)
    - `U2`: `O_NEG`, `AVAILABLE`, expires `2026-12-16` (+7 days — **matches**)
    - `U3`: `O_NEG`, `ISSUED`, expires `2026-12-11` (+2 days — **excluded: not AVAILABLE**)
    - `U4`: `O_NEG`, `AVAILABLE`, expires `2026-12-07` (-2 days — **excluded: already expired**)
    - `U5`: `A_POS`, `AVAILABLE`, expires `2026-12-25` (+16 days — **excluded: > 7 days**)
    - `U6`: `B_POS`, `AVAILABLE`, expires `2026-12-10` (+1 day — **matches**)
- **Known Expected Answer for Pipeline 1:** `{O_NEG=2, B_POS=1}`

---

### Stream Pipeline 1: Expiring Available Stock by Blood Group
- **Written Requirement:** *"From a list of `BloodUnit` records, count how many `AVAILABLE` units per `BloodGroup` expire within the next 0 to 7 days (inclusive) from `today`."*
- **Initial AI Output (Defective):**
  ```java
  Map<BloodGroup, Long> result = units.stream()
      .filter(u -> ChronoUnit.DAYS.between(today, u.expiryDate()) <= 7)
      .collect(Collectors.groupingBy(BloodUnit::bloodGroup, Collectors.counting()));