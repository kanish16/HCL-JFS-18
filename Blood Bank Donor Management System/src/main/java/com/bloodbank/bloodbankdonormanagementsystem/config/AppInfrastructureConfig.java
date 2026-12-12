package com.bloodbank.bloodbankdonormanagementsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AppInfrastructureConfig {

    @Bean
    public Clock systemUtcClock() {
        return Clock.systemUTC();
    }
}