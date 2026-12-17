package com.bloodbank.bloodbankdonormanagementsystem.config;

import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.DonationCamp;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import com.bloodbank.bloodbankdonormanagementsystem.repository.InMemoryRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("postgres")
/**
 * Spring Boot configuration: beans and infrastructure settings use constructor-based dependency wiring.
 */
public class PostgresFallbackRepositoryConfig {

    @Bean
    public CrudRepository<BloodRequest, String> bloodRequestRepository() {
        return new InMemoryRepository<>(BloodRequest::getRequestId);
    }

    @Bean
    public CrudRepository<DonationCamp, String> donationCampRepository() {
        return new InMemoryRepository<>(DonationCamp::getCampId);
    }
}