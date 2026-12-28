package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.LoginRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.LogoutRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.RefreshRequest;
import com.bloodbank.bloodbankdonormanagementsystem.dto.TokenResponse;
import com.bloodbank.bloodbankdonormanagementsystem.security.AppUserJpaEntity;
import com.bloodbank.bloodbankdonormanagementsystem.security.AppUserRepository;
import com.bloodbank.bloodbankdonormanagementsystem.security.JwtService;
import com.bloodbank.bloodbankdonormanagementsystem.security.RefreshTokenJpaEntity;
import com.bloodbank.bloodbankdonormanagementsystem.security.RefreshTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceMockitoTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private AppUserJpaEntity mockUser(boolean enabled, String passwordHash) {
        AppUserJpaEntity user = mock(AppUserJpaEntity.class);
        when(user.isEnabled()).thenReturn(enabled);
        when(user.getPasswordHash()).thenReturn(passwordHash);
        return user;
    }

    // --- LOGIN FLOWS ---

    @Test
    void loginSuccessReturnsAccessAndRefreshTokens() {
        AppUserJpaEntity user = mockUser(true, "hashed-password");
        LoginRequest request = new LoginRequest("staff@bloodbank.org", "Secret@123");

        when(userRepository.findByUsernameIgnoreCase("staff@bloodbank.org")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Secret@123", "hashed-password")).thenReturn(true);
        when(jwtService.generateAccessToken(user)).thenReturn("mock-access-jwt");
        when(jwtService.generateRefreshTokenValue()).thenReturn("mock-raw-refresh");
        when(jwtService.getRefreshExpiry()).thenReturn(Instant.now().plusSeconds(3600));
        when(jwtService.getAccessExpirationSeconds()).thenReturn(900L);

        TokenResponse response = authService.login(request);

        assertEquals("mock-access-jwt", response.accessToken());
        assertEquals("mock-raw-refresh", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900L, response.expiresInSeconds());
        verify(refreshTokenRepository).save(any(RefreshTokenJpaEntity.class));
    }

    @Test
    void loginFailureUnknownUserThrowsUnauthorized() {
        LoginRequest request = new LoginRequest("unknown@bloodbank.org", "Secret@123");
        when(userRepository.findByUsernameIgnoreCase("unknown@bloodbank.org")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.login(request));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(passwordEncoder, never()).matches(any(), any());
        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void loginFailureWrongPasswordThrowsUnauthorized() {
        AppUserJpaEntity user = mockUser(true, "hashed-password");
        LoginRequest request = new LoginRequest("staff@bloodbank.org", "WrongPass");

        when(userRepository.findByUsernameIgnoreCase("staff@bloodbank.org")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPass", "hashed-password")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.login(request));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(jwtService, never()).generateAccessToken(any());
        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void loginFailureDisabledUserThrowsUnauthorized() {
        AppUserJpaEntity user = mock(AppUserJpaEntity.class);
        when(user.isEnabled()).thenReturn(false);
        LoginRequest request = new LoginRequest("disabled@bloodbank.org", "Secret@123");

        when(userRepository.findByUsernameIgnoreCase("disabled@bloodbank.org")).thenReturn(Optional.of(user));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.login(request));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(passwordEncoder, never()).matches(any(), any());
        verify(refreshTokenRepository, never()).save(any());
    }

    // --- REFRESH TOKEN ROTATION FLOWS ---

    @Test
    void refreshSuccessRevokesOldTokenAndIssuesNewPair() {
        String rawToken = "raw-valid-refresh-token";
        String expectedHash = JwtService.sha256(rawToken);
        AppUserJpaEntity user = mock(AppUserJpaEntity.class);
        RefreshTokenJpaEntity stored = mock(RefreshTokenJpaEntity.class);

        when(stored.isRevoked()).thenReturn(false);
        when(stored.getExpiresAtUtc()).thenReturn(Instant.now().plusSeconds(3600));
        when(stored.getUser()).thenReturn(user);
        when(refreshTokenRepository.findByTokenHash(expectedHash)).thenReturn(Optional.of(stored));
        when(jwtService.generateAccessToken(user)).thenReturn("new-access-jwt");
        when(jwtService.generateRefreshTokenValue()).thenReturn("new-raw-refresh");
        when(jwtService.getRefreshExpiry()).thenReturn(Instant.now().plusSeconds(7200));
        when(jwtService.getAccessExpirationSeconds()).thenReturn(900L);

        TokenResponse response = authService.refresh(new RefreshRequest(rawToken));

        assertEquals("new-access-jwt", response.accessToken());
        assertEquals("new-raw-refresh", response.refreshToken());
        verify(stored).revoke();
        verify(refreshTokenRepository).save(any(RefreshTokenJpaEntity.class));
    }

    @Test
    void refreshFailureUnknownTokenThrowsUnauthorized() {
        String rawToken = "non-existent-token";
        when(refreshTokenRepository.findByTokenHash(JwtService.sha256(rawToken))).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.refresh(new RefreshRequest(rawToken))
        );
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(jwtService, never()).generateAccessToken(any());
    }

    @Test
    void refreshFailureRevokedTokenRevokesAllUserTokens() {
        String rawToken = "reused-token";
        AppUserJpaEntity user = mock(AppUserJpaEntity.class);
        when(user.getUserId()).thenReturn(42L);

        RefreshTokenJpaEntity stored = mock(RefreshTokenJpaEntity.class);
        when(stored.isRevoked()).thenReturn(true);
        when(stored.getUser()).thenReturn(user);
        when(refreshTokenRepository.findByTokenHash(JwtService.sha256(rawToken))).thenReturn(Optional.of(stored));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.refresh(new RefreshRequest(rawToken))
        );
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(refreshTokenRepository).revokeAllForUser(42L);
        verify(jwtService, never()).generateAccessToken(any());
    }

    @Test
    void refreshFailureExpiredTokenRevokesAndThrowsUnauthorized() {
        String rawToken = "expired-token";
        RefreshTokenJpaEntity stored = mock(RefreshTokenJpaEntity.class);
        when(stored.isRevoked()).thenReturn(false);
        when(stored.getExpiresAtUtc()).thenReturn(Instant.now().minusSeconds(60));
        when(refreshTokenRepository.findByTokenHash(JwtService.sha256(rawToken))).thenReturn(Optional.of(stored));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.refresh(new RefreshRequest(rawToken))
        );
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(stored).revoke();
        verify(jwtService, never()).generateAccessToken(any());
    }

    // --- LOGOUT FLOW ---

    @Test
    void logoutRevokesExistingRefreshToken() {
        String rawToken = "raw-valid-refresh-token";
        RefreshTokenJpaEntity stored = mock(RefreshTokenJpaEntity.class);
        when(refreshTokenRepository.findByTokenHash(JwtService.sha256(rawToken))).thenReturn(Optional.of(stored));

        authService.logout(new LogoutRequest(rawToken));

        verify(stored).revoke();
    }
}