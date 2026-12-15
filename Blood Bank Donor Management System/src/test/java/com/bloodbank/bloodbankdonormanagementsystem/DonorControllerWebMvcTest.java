package com.bloodbank.bloodbankdonormanagementsystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.cli.enabled=false")
@AutoConfigureMockMvc
@ActiveProfiles("in-memory")
class DonorControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerAndFetchDonorReturnsCreatedAndMaskedPhone() throws Exception {
        String payload = """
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
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/donors/DNR-")))
                .andExpect(jsonPath("$.bloodGroup").value("O-"))
                .andExpect(jsonPath("$.maskedPhone").value("******3210"))
                .andExpect(jsonPath("$.eligibleNow").value(true))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Arjun Krishnan"));

        mockMvc.perform(get(location + "/eligibility"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligibleNow").value(true))
                .andExpect(jsonPath("$.remainingCooldownDays").value(0));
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
}