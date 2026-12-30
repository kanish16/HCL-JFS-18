package com.bloodbank.bloodbankdonormanagementsystem.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

// [CONCEPT: OpenAPI Configuration] Configures Swagger metadata, server information, and bearer authentication.
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bloodBankOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Blood Bank & Donor Management System API")
                        .version("v1.0.0")
                        .description("""
                                Production-grade REST API for Donor Eligibility (FR1), Donation & Blood Unit Inventory (FR2-FR3), \
                                Hospital Blood Requests & FEFO Compatibility Triage (FR4-FR5), Atomic Unit Issuance with Optimistic \
                                Locking (FR6), and Async Donor Alerts & Network Stock Queries (FR7-FR10).
                                
                                **Cross-Cutting Guarantees:**
                                - All timestamps are ISO-8601 UTC (`NFR-06`).
                                - Donor phone numbers are masked (`******3210`) in all payloads and audit logs (`NFR-11`).
                                - All `4xx`/`5xx` errors conform to RFC 7807 `application/problem+json`.
                                """)
                        .contact(new Contact()
                                .name("Blood Bank Engineering Team")
                                .email("api-support@bloodbank.example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development Server (in-memory / postgres)")
                ))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Provide JWT access token obtained from POST /api/v1/auth/login")));
    }
}
