package com.bloodbank.bloodbankdonormanagementsystem.config;

import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.model.DonationCamp;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import com.bloodbank.bloodbankdonormanagementsystem.repository.InMemoryRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"in-memory", "default"})
/**
 * Spring Boot configuration: beans and infrastructure settings use constructor-based dependency wiring.
 */
public class RepositoryProfileConfig {

    @Bean
    public CrudRepository<Donor, String> donorRepository() {
        return new InMemoryRepository<>(Donor::getDonorId);
    }

    @Bean
    public CrudRepository<BloodUnit, String> bloodUnitRepository() {
        return new InMemoryRepository<>(BloodUnit::getBarcode);
    }

    @Bean
    public CrudRepository<BloodRequest, String> bloodRequestRepository() {
        return new InMemoryRepository<>(BloodRequest::getRequestId);
    }

    @Bean
    public CrudRepository<DonationCamp, String> donationCampRepository() {
        return new InMemoryRepository<>(DonationCamp::getCampId);
    }
}