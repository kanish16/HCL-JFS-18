package com.hcl.jfs.fundamentals.controller;

import com.hcl.jfs.fundamentals.config.AppServiceProperties;
import java.util.List;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/config")
public class ServiceConfigController {

    private final AppServiceProperties appServiceProperties;
    private final Environment environment;

    public ServiceConfigController(AppServiceProperties appServiceProperties, Environment environment) {
        this.appServiceProperties = appServiceProperties;
        this.environment = environment;
    }

    @GetMapping
    public Map<String, Object> getConfiguration() {
        return Map.of(
                "activeProfiles", List.of(environment.getActiveProfiles()),
                "serviceName", appServiceProperties.serviceName(),
                "maxRetryAttempts", appServiceProperties.maxRetryAttempts(),
                "featureAnalyticsEnabled", appServiceProperties.featureAnalyticsEnabled()
        );
    }
}
