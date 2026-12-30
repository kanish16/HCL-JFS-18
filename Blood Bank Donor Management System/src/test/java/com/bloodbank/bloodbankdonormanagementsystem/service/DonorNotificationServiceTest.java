package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.NotificationResultDto;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.lenient;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonorNotificationServiceTest {

    @Mock
    private CrudRepository<Donor, String> donorRepo;

    private DonorNotificationService service;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-29T00:00:00Z"), ZoneOffset.UTC);
        service = new DonorNotificationService(donorRepo, fixedClock);
    }

    @AfterEach
    void tearDown() {
        service.shutdown();
    }

    private BloodRequest mockRequest(String bloodGroup, String component) {
        BloodRequest req = mock(BloodRequest.class);
        when(req.getRequestId()).thenReturn("REQ-100");
        when(req.getBloodGroup()).thenReturn(bloodGroup);
        when(req.getComponentType()).thenReturn(component);
        lenient().when(req.getHospitalName()).thenReturn("City Hospital");
        return req;
    }

    private Donor mockDonor(String id, String group, String phone, boolean eligible) {
        Donor donor = mock(Donor.class);
        when(donor.getDonorId()).thenReturn(id);
        when(donor.getBloodGroup()).thenReturn(group);
        when(donor.getPhone()).thenReturn(phone);
        when(donor.isEligibleToDonate()).thenReturn(eligible);
        return donor;
    }

    @Test
    void sendEmergencyAlertsAsyncReturnsEmptyWhenNoEligibleDonors() {
        when(donorRepo.findAll()).thenReturn(List.of());
        BloodRequest req = mock(BloodRequest.class);
        when(req.getRequestId()).thenReturn("REQ-EMPTY");
        when(req.getBloodGroup()).thenReturn("O+");
        when(req.getComponentType()).thenReturn("RBC");

        List<NotificationResultDto> results = service.sendEmergencyAlertsAsync(req).join();
        assertTrue(results.isEmpty());
    }

    @Test
    void sendEmergencyAlertsAsyncTriggersFallbackForPhoneEndingInZero() {
        Donor failingDonor = mockDonor("D-1", "O+", "9876543210", true);
        when(donorRepo.findAll()).thenReturn(List.of(failingDonor));

        List<NotificationResultDto> results = service.sendEmergencyAlertsAsync(mockRequest("O+", "RBC")).join();

        assertEquals(1, results.size());
        assertFalse(results.get(0).success());
        assertTrue(results.get(0).toString().contains("FALLBACK"));
    }

    @Test
    void sendEmergencyAlertsAsyncDispatchesToCompatibleEligibleDonor() {
        Donor donor = mockDonor("D-2", "O+", "9876543211", true);
        when(donorRepo.findAll()).thenReturn(List.of(donor));

        List<NotificationResultDto> results = service.sendEmergencyAlertsAsync(mockRequest("O+", "RBC")).join();

        assertEquals(1, results.size());
        assertEquals("D-2", results.get(0).donorId());
    }
}