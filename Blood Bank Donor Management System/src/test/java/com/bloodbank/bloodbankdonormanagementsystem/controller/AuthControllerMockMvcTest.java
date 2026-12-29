package com.bloodbank.bloodbankdonormanagementsystem.controller;

import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.dto.LoginRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.LogoutRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.RefreshRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.TokenResponse;
import com.bloodbank.bloodbankdonormanagementsystem.model.BloodRequest;
import com.bloodbank.bloodbankdonormanagementsystem.model.DonationCamp;
import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import com.bloodbank.bloodbankdonormanagementsystem.service.DonorManagementService;
import com.bloodbank.bloodbankdonormanagementsystem.security.JwtAuthenticationFilter;
import com.bloodbank.bloodbankdonormanagementsystem.security.JwtService;
import com.bloodbank.bloodbankdonormanagementsystem.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.cli.enabled=false")
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("postgres")
class AuthControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CrudRepository<Donor, String> donorRepository;

    @MockBean
    private CrudRepository<BloodUnit, String> bloodUnitRepository;

    @MockBean
    private CrudRepository<BloodRequest, String> bloodRequestRepository;

    @MockBean
    private CrudRepository<DonationCamp, String> donationCampRepository;

    @MockBean
    private DonorManagementService donorManagementService;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private JwtService jwtService;

    @Test
    void loginReturns200AndTokenPair() throws Exception {
        TokenResponse tokenResponse = new TokenResponse("access-jwt", "refresh-raw", "Bearer", 900L);
        when(authService.login(any(LoginRequest.class))).thenReturn(tokenResponse);

        LoginRequest request = new LoginRequest("staff@bloodbank.org", "Secret@123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-jwt"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-raw"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void loginInvalidCredentialsReturns401() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        LoginRequest request = new LoginRequest("staff@bloodbank.org", "WrongPass");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginBlankFieldsReturns400() throws Exception {
        LoginRequest invalid = new LoginRequest("", "");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refreshReturns200AndNewTokenPair() throws Exception {
        TokenResponse tokenResponse = new TokenResponse("new-access-jwt", "new-refresh-raw", "Bearer", 900L);
        when(authService.refresh(any(RefreshRequest.class))).thenReturn(tokenResponse);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshRequest("old-refresh"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-jwt"))
                .andExpect(jsonPath("$.refreshToken").value("new-refresh-raw"));
    }

    @Test
    void logoutReturns204Or200() throws Exception {
        doNothing().when(authService).logout(any(LogoutRequest.class));

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LogoutRequest("valid-refresh"))))
                .andExpect(status().is2xxSuccessful());
    }
}