package com.bloodbank.bloodbankdonormanagementsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
/**
 * Spring Boot configuration: beans and infrastructure settings use constructor-based dependency wiring.
 */
public class AppInfrastructureConfig {

    @Bean
    public Clock systemUtcClock() {
        return Clock.systemUTC();
    }
}