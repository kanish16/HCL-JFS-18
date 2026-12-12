
```mermaid
flowchart TD
subgraph CLI_AND_API ["Entry Points (Thin Adapters)"]
CLI["BloodBankCliRunner<br/>(CommandLineRunner)"]
REST["BloodBankRestController<br/>(Future REST / ProblemDetail)"]
end

    subgraph SERVICES ["Application & Domain Services (@Service)"]
        DMS["DonorManagementService"]
        DS["DonationService (@Transactional)"]
        HRS["HospitalRequestService"]
        ITS["InventoryTriageService"]
        UIS["UnitIssuanceService (@Transactional)"]
        BBRS["BloodBankReportingService"]
        DNS["DonorNotificationService (Async)"]
        NAS["NetworkAvailabilityService (Async)"]
    end

    subgraph STRATEGIES ["Strategy Beans (@Component)"]
        CSR["CompatibilityStrategyRegistry"]
        RBC["RedBloodCellCompatibilityStrategy"]
        PLS["PlasmaCompatibilityStrategy"]
        PLT["PlateletCompatibilityStrategy"]
    end

    subgraph REPOS_AND_INFRA ["Repositories (@Repository) & Infrastructure (@Bean)"]
        DR["DonorRepository"]
        BUR["BloodUnitRepository"]
        BRR["BloodRequestRepository"]
        DCR["DonationCampRepository"]
        UIR["UnitIssuanceRepository"]
        CLK["Clock (UTC)"]
        EXEC["ExecutorService (alert / network)"]
    end

    CLI --> DMS & DS & HRS & ITS & UIS & BBRS & DNS & NAS
    REST --> DMS & DS & HRS & ITS & UIS & BBRS

    DMS --> DR & CLK
    DS --> DR & BUR & DCR & CLK
    HRS --> BRR & CLK
    ITS --> BUR & BRR & CSR
    UIS --> BRR & BUR & UIR & CSR & CLK
    BBRS --> DR & BUR & BRR & CLK
    DNS --> DR & EXEC & CLK
    NAS --> EXEC

    CSR --> RBC & PLS & PLT

```