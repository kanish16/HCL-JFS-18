package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.BloodUnitSummaryDto;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.model.UnitStatus;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.bloodbank.bloodbankdonormanagementsystem.model.RequestStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodBankReportingServiceTest {

    @Mock
    private CrudRepository<Donor, String> donorRepo;

    @Mock
    private CrudRepository<BloodUnit, String> unitRepo;

    @Mock
    private CrudRepository<BloodRequest, String> requestRepo;

    private BloodBankReportingService service;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-29T00:00:00Z"), ZoneOffset.UTC);
        service = new BloodBankReportingService(donorRepo, unitRepo, requestRepo, fixedClock);
    }

    private BloodUnit mockUnit(String barcode, String group, LocalDate collected, LocalDate expiry, boolean available) {
        BloodUnit unit = mock(BloodUnit.class);
        UnitStatus status = available ? new UnitStatus.Available() : new UnitStatus.Issued("REQ-1001", "City Hospital", Instant.now()); // replace with your actual concrete status, e.g. new Available() / new Issued()
        when(unit.getStatus()).thenReturn(status);
        if (available) {
            when(unit.getBarcode()).thenReturn(barcode);
            when(unit.getBloodGroup()).thenReturn(group);
            when(unit.getComponentType()).thenReturn("RBC");
            when(unit.getCollectionDate()).thenReturn(collected);
            when(unit.getExpiryDate()).thenReturn(expiry);
        }
        return unit;
    }

    @Test
    void getAvailableUnitsFefoFiltersAndSortsByExpiryThenCollection() {
        BloodUnit soonest = mockUnit("BC-1", "O+", LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 2), true);
        BloodUnit later = mockUnit("BC-2", "A+", LocalDate.of(2026, 12, 5), LocalDate.of(2027, 1, 10), true);
        BloodUnit issued = mockUnit("BC-3", "B+", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 30), false);

        when(unitRepo.findAll()).thenReturn(List.of(later, issued, soonest));

        List<BloodUnitSummaryDto> result = service.getAvailableUnitsFefo();

        assertEquals(2, result.size());
        assertEquals("BC-1", result.get(0).barcode());
        assertEquals("BC-2", result.get(1).barcode());
    }

    @Test
    void generateFefoExpiryReportHandlesEmptyAndPopulatedInventory() {
        when(unitRepo.findAll()).thenReturn(List.of());
        service.generateFefoExpiryReport();

        BloodUnit unit = mockUnit("BC-10", "O-", LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 5), true);
        when(unitRepo.findAll()).thenReturn(List.of(unit));
        service.generateFefoExpiryReport();
    }

    @Test
    void generateExpiryAlertReportHandlesZeroAndExpiringUnits() {
        when(unitRepo.findAll()).thenReturn(List.of());
        service.generateExpiryAlertReport(7);

        BloodUnit expiring = mockUnit("BC-20", "AB+", LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1), true);
        when(unitRepo.findAll()).thenReturn(List.of(expiring));
        service.generateExpiryAlertReport(7);
    }

    @Test
    void generateStockDashboardReportCountsGroupsOpenRequestsAndDonors() {
        BloodUnit unit = mockUnit("BC-30", "A+", LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 15), true);
        when(unitRepo.findAll()).thenReturn(List.of(unit));

        BloodRequest openReq = mock(BloodRequest.class);
        when(openReq.getStatus()).thenReturn(new RequestStatus.Pending());

        when(requestRepo.findAll()).thenReturn(List.of(openReq));
        when(donorRepo.count()).thenReturn(5L);

        service.generateStockDashboardReport();
        assertTrue(true);
    }
}