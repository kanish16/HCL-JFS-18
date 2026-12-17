# Entity-Relationship (ER) Diagram — 3NF Normalized Schema

## 1. Implemented ER Diagram

This diagram reflects only the four tables created by the checked-in Flyway migrations. Unimplemented entities mentioned in older documentation are not shown.

```mermaid
erDiagram
    DONORS ||--o{ BLOOD_UNITS : donates
    BLOOD_REQUESTS ||--o{ UNIT_ISSUANCES : fulfills
    BLOOD_UNITS ||--o| UNIT_ISSUANCES : issues

    DONORS {
        varchar20 donor_id PK
        varchar100 full_name
        int age
        numeric5_2 weight_kg
        varchar5 blood_group
        varchar15 phone UK
        date last_donation_date
        boolean eligible
        bigint version
        timestamptz created_at_utc
        timestamptz updated_at_utc
    }

    BLOOD_UNITS {
        varchar20 barcode PK
        varchar20 donor_id FK
        varchar5 blood_group
        varchar20 component_type
        date collection_date
        date expiry_date
        varchar20 status
        bigint version
        timestamptz created_at_utc
    }

    BLOOD_REQUESTS {
        varchar20 request_id PK
        varchar120 hospital_name
        varchar5 blood_group
        varchar20 component_type
        int units_required
        varchar15 urgency
        varchar20 status
        bigint version
        timestamptz created_at_utc
    }

    UNIT_ISSUANCES {
        varchar20 issuance_id PK
        varchar20 request_id FK
        varchar20 unit_barcode FK, UK
        numeric10_2 processing_fee
        timestamptz issued_at_utc
    }
```

## 2. Cardinalities and Foreign Keys

| Parent           | Child            | Cardinality | Foreign key                                               | Meaning                                                                  |
|------------------|------------------|------------:|-----------------------------------------------------------|--------------------------------------------------------------------------|
| `DONORS`         | `BLOOD_UNITS`    | 1 to 0-many | `BLOOD_UNITS.donor_id` → `DONORS.donor_id`                | A donor may contribute many units; each unit has one donor.              |
| `BLOOD_REQUESTS` | `UNIT_ISSUANCES` | 1 to 0-many | `UNIT_ISSUANCES.request_id` → `BLOOD_REQUESTS.request_id` | One request may contain several fulfilled-unit records.                  |
| `BLOOD_UNITS`    | `UNIT_ISSUANCES` | 1 to 0-or-1 | `UNIT_ISSUANCES.unit_barcode` → `BLOOD_UNITS.barcode`     | Each unit may be issued at most once because `unit_barcode` is `UNIQUE`. |

## 3. 3NF Normalization

### First Normal Form (1NF)

Every table stores atomic values. Repeated units or issuance records are separate rows, not repeated columns or comma-separated lists.

### Second Normal Form (2NF)

All primary keys are single-column keys, so there is no partial dependency on part of a composite key:

- `donor_id` determines the donor's profile attributes.
- `barcode` determines the blood-unit attributes.
- `request_id` determines the hospital request attributes.
- `issuance_id` determines the issuance facts.

### Third Normal Form (3NF)

Non-key attributes depend on the primary key directly, not on another non-key attribute.

| Table            | Primary key   | 3NF design                                                                                                                                        |
|------------------|---------------|---------------------------------------------------------------------------------------------------------------------------------------------------|
| `donors`         | `donor_id`    | Stores donor facts once. `phone`, age, weight, eligibility, and donation date are attributes of the donor, not derived from another donor column. |
| `blood_units`    | `barcode`     | Stores unit facts once. Donor details are not duplicated; `donor_id` is the relationship foreign key.                                             |
| `blood_requests` | `request_id`  | Stores hospital request facts once. Hospital name and requested blood requirements belong to the request.                                         |
| `unit_issuances` | `issuance_id` | Stores only issuance-specific facts plus request and unit foreign keys. Request and unit details are not copied into the issuance row.            |

### Dependencies avoided

- `request_id → hospital_name` is not repeated in `unit_issuances`; join to `blood_requests` instead.
- `barcode → donor_id` is not repeated in `unit_issuances`; join through `blood_units`.
- `donor_id → full_name` is not repeated in `blood_units`; join through `donors`.
- No composite-key partial dependency exists because all four primary keys are single columns.

## 4. Referential and Domain Integrity

- **Primary keys:** `donor_id`, `barcode`, `request_id`, and `issuance_id` are unique keys.
- **Foreign keys:** Blood units reference donors; issuances reference requests and units.
- **Restrict deletion:** `ON DELETE RESTRICT` prevents deleting referenced parent rows.
- **Uniqueness:** A phone is unique, and `unit_issuances.unit_barcode` is unique so one unit cannot be issued twice.
- **NOT NULL:** Required identifiers and business values are enforced in SQL.
- **CHECK constraints:** Age, weight, blood groups, component values, expiry, statuses, units-required range, urgency, and processing fee are constrained.
- **Indexes:** Blood-group, unit donor, FEFO, and request status/urgency indexes support frequent queries.
- **Version fields:** `@Version` supports optimistic locking but is not a transitive or derived business dependency.

## 5. JPA Relationship Alignment

- `DonorJpaEntity` uses `@OneToMany(mappedBy = "donor", fetch = FetchType.LAZY)`.
- `BloodUnitJpaEntity` uses `@ManyToOne(fetch = FetchType.LAZY)` for the donor relation.
- `BloodRequestJpaEntity` uses `@OneToMany(mappedBy = "bloodRequest", fetch = FetchType.LAZY)`.
- `UnitIssuanceJpaEntity` uses lazy `@ManyToOne` to a request and lazy `@OneToOne` to a unit.

The JPA model and Flyway tables use the same relationship ownership. Entity collections are not exposed directly in API DTOs, reducing recursion risk.

## 6. 3NF Placement Rule

- Put **donor facts** in `donors`.
- Put **blood-unit facts** in `blood_units`.
- Put **request facts** in `blood_requests`.
- Put **issuance facts** in `unit_issuances`.
- Use foreign keys to connect entities rather than duplicating parent attributes.
