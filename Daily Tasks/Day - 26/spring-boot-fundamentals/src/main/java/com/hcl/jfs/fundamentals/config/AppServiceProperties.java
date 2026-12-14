package com.hcl.jfs.fundamentals.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.service")
public record AppServiceProperties(
        String serviceName,
        int maxRetryAttempts,
        boolean featureAnalyticsEnabled
) {
}
