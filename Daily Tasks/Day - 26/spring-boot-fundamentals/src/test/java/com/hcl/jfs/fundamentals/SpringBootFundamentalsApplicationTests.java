package com.hcl.jfs.fundamentals;

import com.hcl.jfs.fundamentals.config.AppServiceProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("prod")
class SpringBootFundamentalsApplicationTests {

    @Autowired
    private AppServiceProperties appServiceProperties;

    @Test
    void bindsProductionServiceProperties() {
        assertThat(appServiceProperties.serviceName()).isEqualTo("JFS18-Core-Service [PROD]");
        assertThat(appServiceProperties.maxRetryAttempts()).isEqualTo(2);
        assertThat(appServiceProperties.featureAnalyticsEnabled()).isFalse();
    }
}
