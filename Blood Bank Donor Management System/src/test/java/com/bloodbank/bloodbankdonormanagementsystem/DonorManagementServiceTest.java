package com.bloodbank.bloodbankdonormanagementsystem;

import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorEligibilityDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.DonorRegistrationRequest;
import com.bloodbank.bloodbankdonormanagementsystem.exception.DonorIneligibleException;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import com.bloodbank.bloodbankdonormanagementsystem.service.DonorManagementService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "app.cli.enabled=false")
@ActiveProfiles("in-memory")
/**
 * Application component: small, focused class or interface owned by this package.
 */
class DonorManagementServiceTest {

    @Autowired
    private DonorManagementService donorManagementService;

    @Autowired
    private CrudRepository<Donor, String> donorRepository;

    @Test
    void verifyInMemoryProfileInjectsServiceAndRegistersEligibleDonor() {
        assertEquals("IN_MEMORY", donorManagementService.getActivePersistenceMode());

        DonorRegistrationRequest request = new DonorRegistrationRequest(
                "Karthik Subramanian", 26, 68.5, "O+", "9876543210");

        DonorEligibilityDto result = donorManagementService.registerDonor(request);

        assertNotNull(result.donorId());
        assertEquals("O+", result.bloodGroup());
        assertEquals("******3210", result.maskedPhone());
        assertTrue(result.eligibleNow());
        assertTrue(donorRepository.findById(result.donorId()).isPresent());
    }

    @Test
    void verifyUnderweightDonorRejectedBeforePersistence() {
        int initialCount = donorRepository.findAll().size();
        DonorRegistrationRequest underweight = new DonorRegistrationRequest(
                "Ananya Devi", 22, 44.0, "A+", "9876501234");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                donorManagementService.registerDonor(underweight));
        assertTrue(ex.getMessage().contains("50.0 kg"));
        assertEquals(initialCount, donorRepository.findAll().size());
    }

    @Test
    void verifyCooldownCalculationAndBloodGroupFiltering() {
        LocalDate recentDate = LocalDate.now().minusDays(20);
        LocalDate readyDate = LocalDate.now().minusDays(120);

        Donor recentDonor = new Donor("Vikram Menon", 30, 72.0, "B-", "9123456789", recentDate);
        Donor readyDonor = new Donor("Meera Nair", 29, 60.0, "B-", "9123456780", readyDate);

        donorRepository.save(recentDonor);
        donorRepository.save(readyDonor);

        DonorEligibilityDto cooldownStatus = donorManagementService.evaluateDonorEligibility(recentDonor.getDonorId());
        assertFalse(cooldownStatus.eligibleNow());
        assertEquals(recentDate.plusDays(90), cooldownStatus.nextEligibleDate());

        List<DonorEligibilityDto> eligibleBMinus = donorManagementService.findEligibleDonorsByBloodGroup("B-");
        assertTrue(eligibleBMinus.stream().anyMatch(d -> d.donorId().equals(readyDonor.getDonorId())));
        assertFalse(eligibleBMinus.stream().anyMatch(d -> d.donorId().equals(recentDonor.getDonorId())));
    }
}