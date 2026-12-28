package com.bloodbank.bloodbankdonormanagementsystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.cli.enabled=false")
@AutoConfigureMockMvc
@ActiveProfiles("in-memory")
/**
 * Application component: small, focused class or interface owned by this package.
 */
@WithMockUser(roles = "STAFF")
class DonorControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullDonorLifecycleIncludingPatchAndNestedDonations() throws Exception {
        String registerPayload = """
                {
                  "fullName": "Arjun Krishnan",
                  "age": 28,
                  "weightKg": 71.0,
                  "bloodGroup": "o-",
                  "phone": "9876543210"
                }
                """;

        String location = mockMvc.perform(post("/api/v1/donors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/donors/DNR-")))
                .andExpect(jsonPath("$.bloodGroup").value("O-"))
                .andExpect(jsonPath("$.maskedPhone").value("******3210"))
                .andExpect(jsonPath("$.eligibleNow").value(true))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        // 1. GET /api/v1/donors/{donorId}
        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Arjun Krishnan"));

        // 2. PATCH /api/v1/donors/{donorId}
        String patchPayload = """
                {
                  "weightKg": 73.5,
                  "phone": "9876509876"
                }
                """;
        mockMvc.perform(patch(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maskedPhone").value("******9876"));

        // 3. POST /api/v1/donors/{donorId}/donations (Nested Resource Creation)
        String donationPayload = """
                {
                  "componentType": "PRBC"
                }
                """;
        mockMvc.perform(post(location + "/donations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(donationPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/donations/UNT-")))
                .andExpect(jsonPath("$.bloodGroup").value("O-"))
                .andExpect(jsonPath("$.componentType").value("PRBC"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        // 4. GET /api/v1/donors/{donorId}/donations (Nested Resource History)
        mockMvc.perform(get(location + "/donations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].componentType").value("PRBC"));

        // 5. GET /api/v1/donors/{donorId}/eligibility (90-day cooldown now active)
        mockMvc.perform(get(location + "/eligibility"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligibleNow").value(false))
                .andExpect(jsonPath("$.remainingCooldownDays").value(90));

        // 6. Second nested donation during cooldown returns 422 ProblemDetail
        mockMvc.perform(post(location + "/donations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(donationPayload))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Business Rule Violation"));
    }

    @Test
    void invalidRegistrationReturnsRfc7807ProblemDetail() throws Exception {
        String invalidPayload = """
                {
                  "fullName": "A",
                  "age": 16,
                  "weightKg": 42.0,
                  "bloodGroup": "INVALID",
                  "phone": "123"
                }
                """;

        mockMvc.perform(post("/api/v1/donors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.correlationId").isNotEmpty())
                .andExpect(jsonPath("$.timestampUtc").isNotEmpty());
    }

    @Test
    void unknownDonorReturnsNotFoundProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/donors/DNR-9999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void openApiDocsEndpointExposesDocumentedPathsAndErrorSchemas() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Blood Bank & Donor Management System API"))
                .andExpect(jsonPath("$.paths['/api/v1/donors'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/donors/{donorId}'].patch").exists())
                .andExpect(jsonPath("$.paths['/api/v1/donors/{donorId}/donations'].post").exists());
    }
}