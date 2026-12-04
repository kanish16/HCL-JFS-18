# Entity-Relationship (ER) Diagram — Blood Bank & Donor Management System

## 1. Visual ER Diagram (Mermaid.js)

```mermaid
erDiagram
    APP_USERS ||--o| DONORS : "registers_as (0..1)"
    APP_USERS ||--o{ BLOOD_REQUESTS : "places (0..*)"
    APP_USERS ||--o{ DONATION_CAMPS : "organizes (0..*)"
    APP_USERS ||--o{ UNIT_ISSUANCES : "authorizes (0..*)"
    APP_USERS ||--o{ AUDIT_LOGS : "triggers (0..*)"

    DONORS ||--o{ BLOOD_UNITS : "donates (0..*)"
    DONATION_CAMPS ||--o{ BLOOD_UNITS : "collects_at (0..*)"

    BLOOD_REQUESTS ||--o{ UNIT_ISSUANCES : "fulfilled_by (0..*)"
    BLOOD_UNITS ||--o| UNIT_ISSUANCES : "dispatched_in (0..1)"
    BLOOD_REQUESTS ||--o{ NOTIFICATION_LOGS : "triggers_alerts (0..*)"
    DONORS ||--o{ NOTIFICATION_LOGS : "receives (0..*)"

    APP_USERS {
        varchar(36) id PK "UUID / USR-xxxx"
        varchar(50) username UK "NOT NULL"
        varchar(120) email UK "NOT NULL"
        varchar(60) password_hash "BCrypt (NFR-02)"
        varchar(20) role "ADMIN | STAFF | HOSPITAL | DONOR (NFR-01)"
        boolean active "DEFAULT TRUE"
        timestamptz created_at_utc "NOT NULL (NFR-06)"
        timestamptz updated_at_utc "NOT NULL (NFR-06)"
    }

    DONORS {
        varchar(36) donor_id PK "DNR-xxxx"
        varchar(36) user_id FK "NULLABLE, UK -> APP_USERS.id (NFR-03)"
        varchar(100) full_name "NOT NULL"
        int age "CHECK (age BETWEEN 18 AND 65)"
        decimal(5_2) weight_kg "CHECK (weight_kg >= 45.0)"
        varchar(5) blood_group "A+ | A- | B+ | B- | AB+ | AB- | O+ | O-"
        varchar(15) phone "NOT NULL"
        date last_donation_date "NULLABLE (UTC)"
        boolean eligible "DEFAULT TRUE"
        bigint version "Optimistic Lock @Version (NFR-05)"
        timestamptz created_at_utc "NOT NULL (NFR-06)"
    }

    DONATION_CAMPS {
        varchar(36) camp_id PK "CMP-xxxx"
        varchar(36) organizer_user_id FK "NOT NULL -> APP_USERS.id"
        varchar(120) camp_name "NOT NULL"
        varchar(200) venue_address "NOT NULL"
        date camp_date "NOT NULL"
        time start_time "NOT NULL"
        time end_time "NOT NULL"
        int target_units "CHECK (target_units > 0)"
        varchar(20) status "SCHEDULED | ACTIVE | COMPLETED | CANCELLED"
        timestamptz created_at_utc "NOT NULL (NFR-06)"
    }

    BLOOD_UNITS {
        varchar(36) barcode PK "UNT-xxxx"
        varchar(36) donor_id FK "NOT NULL -> DONORS.donor_id"
        varchar(36) camp_id FK "NULLABLE -> DONATION_CAMPS.camp_id"
        varchar(5) blood_group "NOT NULL (Indexed NFR-04)"
        varchar(20) component_type "WHOLE_BLOOD | PRBC | PLATELETS | FFP"
        date collection_date "NOT NULL (UTC)"
        date expiry_date "NOT NULL, Indexed FEFO (NFR-04)"
        varchar(20) status "AVAILABLE | RESERVED | ISSUED | EXPIRED | DISCARDED"
        bigint version "Optimistic Lock @Version (NFR-05)"
        timestamptz created_at_utc "NOT NULL (NFR-06)"
    }

    BLOOD_REQUESTS {
        varchar(36) request_id PK "REQ-xxxx"
        varchar(36) requested_by_user_id FK "NOT NULL -> APP_USERS.id (NFR-03)"
        varchar(120) hospital_name "NOT NULL"
        varchar(5) blood_group "NOT NULL"
        varchar(20) component_type "PRBC | FFP | PLATELETS | WHOLE_BLOOD"
        int units_required "CHECK (units_required > 0)"
        int units_fulfilled "DEFAULT 0"
        varchar(15) urgency "STAT | URGENT | ROUTINE (Indexed)"
        varchar(20) status "PENDING | FULFILLED | CANCELLED"
        timestamptz requested_at_utc "NOT NULL (NFR-06)"
        timestamptz required_by_utc "NULLABLE (NFR-06)"
        bigint version "Optimistic Lock @Version (NFR-05)"
    }

    UNIT_ISSUANCES {
        varchar(36) issuance_id PK "ISS-xxxx"
        varchar(36) request_id FK "NOT NULL -> BLOOD_REQUESTS.request_id"
        varchar(36) unit_barcode FK "UNIQUE, NOT NULL -> BLOOD_UNITS.barcode"
        varchar(36) issued_by_staff_id FK "NOT NULL -> APP_USERS.id"
        decimal(12_2) processing_fee "BigDecimal DECIMAL(12,2) (NFR-06)"
        timestamptz issued_at_utc "NOT NULL (NFR-06)"
    }

    NOTIFICATION_LOGS {
        varchar(36) notification_id PK "NTF-xxxx"
        varchar(36) correlation_id "NOT NULL, Indexed (NFR-11)"
        varchar(36) request_id FK "NOT NULL -> BLOOD_REQUESTS.request_id"
        varchar(36) donor_id FK "NOT NULL -> DONORS.donor_id"
        varchar(15) masked_recipient "******1234 (No Raw PII NFR-11)"
        varchar(15) delivery_status "DELIVERED | FALLBACK"
        varchar(255) failure_reason "NULLABLE"
        timestamptz processed_at_utc "NOT NULL (NFR-06)"
    }

    AUDIT_LOGS {
        varchar(36) audit_id PK "AUD-xxxx"
        varchar(36) correlation_id "NOT NULL, Indexed (NFR-11)"
        varchar(36) actor_user_id FK "NULLABLE -> APP_USERS.id"
        varchar(50) action_type "DONOR_REGISTERED | UNIT_ISSUED | REQUEST_CREATED"
        varchar(40) target_entity_type "DONOR | BLOOD_UNIT | BLOOD_REQUEST"
        varchar(36) target_entity_id "NOT NULL"
        timestamptz occurred_at_utc "NOT NULL (NFR-06)"
    }

```
## 4. Business-Rule Constraints, Justified Indexes & Reporting View

### Named Business-Rule Constraints (`schema.sql`)
- `chk_donor_age_range`: Enforces donor eligibility age `18..65`.
- `chk_donor_min_weight`: Enforces minimum donor body weight `>= 45.00 kg`.
- `chk_camp_time_window`: Guarantees `end_time > start_time` on all donation camps.
- `chk_unit_shelf_life_window`: Ensures `expiry_date >= collection_date` and caps component shelf life at `<= 366` days (FFP max).
- `chk_request_fulfillment_bounds`: Prevents over-fulfillment (`0 <= units_fulfilled <= units_required`) under concurrent unit issuance (**NFR-05**).
- `chk_request_due_after_created`: Ensures `required_by_utc >= requested_at_utc` (**NFR-06**).
- `chk_issuance_fee_non_negative`: Guarantees `processing_fee >= 0.00` on `DECIMAL(12,2)` (**NFR-06**).
- `chk_notification_status_and_reason` & `chk_notification_masked_pii`: Requires a non-empty `failure_reason` whenever `delivery_status = 'FALLBACK'` and mandates masked phone formatting (`******xxxx`) (**NFR-11**).

### Justified Indexes (`NFR-04`)
1. **`idx_blood_units_fefo_available` on `blood_units (component_type, blood_group, expiry_date ASC) WHERE status = 'AVAILABLE'`**:
    - *Rationale:* Eliminates table scans and `ORDER BY expiry_date` sorts for FEFO compatible unit suggestions (`FR5`) and 3-day expiry alerts (`FR7`). Filtering via a partial index on `status = 'AVAILABLE'` excludes historical `ISSUED`/`EXPIRED` rows, keeping the B-tree small and memory-resident at 10k+ rows.
2. **`idx_blood_requests_open_triage` on `blood_requests (urgency, requested_at_utc ASC, blood_group) WHERE status = 'PENDING'`**:
    - *Rationale:* Supports real-time triage priority queues (`FR4`, `FR8`) without scanning completed historical requests.

### Reporting View (`NFR-11`)
- **`vw_fefo_inventory_summary`**: Joins `blood_units`, `donors`, and `donation_camps` to compute live `days_until_expiry` and `expiry_risk_tier` (`EXPIRED`, `CRITICAL_3_DAYS`, `WARNING_7_DAYS`, `HEALTHY`) while excluding raw donor phone PII.