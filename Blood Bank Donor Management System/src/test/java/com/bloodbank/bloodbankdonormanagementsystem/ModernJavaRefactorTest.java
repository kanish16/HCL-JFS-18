package com.bloodbank.bloodbankdonormanagementsystem;

import com.bloodbank.bloodbankdonormanagementsystem.dto.BloodUnitSummaryDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorRegistrationRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.NotificationResultDto;
import com.bloodbank.bloodbankdonormanagementsystem.model.*;
import com.bloodbank.bloodbankdonormanagementsystem.util.NotificationTemplates;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Application component: small, focused class or interface owned by this package.
 */

class ModernJavaRefactorTest {

    @Test
    void testSealedUnitStatusSwitchExpressions() {
        UnitStatus available = new UnitStatus.Available();
        assertTrue(available.isAvailableForIssue());
        assertEquals("AVAILABLE", available.displayLabel());

        Instant fixedUtc = Instant.parse("2026-12-02T03:30:00Z");
        UnitStatus issued = new UnitStatus.Issued("REQ-7001", "Apollo", fixedUtc);
        assertFalse(issued.isAvailableForIssue());
        assertEquals("ISSUED (REQ-7001)", issued.displayLabel());
    }

    @Test
    void testSealedRequestStatusLifecycle() {
        RequestStatus pending = new RequestStatus.Pending();
        assertTrue(pending.isOpen());

        RequestStatus fulfilled = new RequestStatus.Fulfilled("UNT-5001", Instant.now(Clock.systemUTC()));
        assertFalse(fulfilled.isOpen());
        assertEquals("FULFILLED [UNT-5001]", fulfilled.displayLabel());
    }

    @Test
    void testDtoRecordsAndPiiMasking() {
        DonorRegistrationRequest reg = new DonorRegistrationRequest("  Kanishkar  ", 21, 62.0, " o+ ", " 7904386185 ");
        assertEquals("Kanishkar", reg.fullName());
        assertEquals("O+", reg.bloodGroup());
        assertEquals("******6185", NotificationResultDto.maskPhone(reg.phone()));

        BloodUnit unit = new BloodUnit("DNR-1001", "O+", "PRBC");
        BloodUnitSummaryDto summary = BloodUnitSummaryDto.fromEntity(unit);
        assertEquals("AVAILABLE", summary.statusLabel());
    }

    @Test
    void testTextBlockNotificationTemplate() {
        Donor donor = new Donor("Mohammed Zaid", 28, 70.0, "O-", "9876543214");
        BloodRequest request = new BloodRequest("Apollo", "O-", "PRBC", 2, "STAT");

        String alert = NotificationTemplates.renderEmergencyDonorAlert(donor, request, "corr-1234");
        assertTrue(alert.contains("[URGENT BLOOD DONATION ALERT] - Ref: corr-1234"));
        assertTrue(alert.contains("Apollo"));
        assertTrue(alert.contains("\n"));
    }
}