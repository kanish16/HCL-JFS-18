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
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.context.annotation.Profile;

import java.time.Instant;

@Service
@Profile("postgres")
public class AuthService {

    private final AppUserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AppUserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        AppUserJpaEntity user = userRepository.findByUsernameIgnoreCase(request.username())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        return issueTokenPair(user);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest request) {
        String hash = JwtService.sha256(request.refreshToken());
        RefreshTokenJpaEntity stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));

        if (stored.isRevoked()) {
            refreshTokenRepository.revokeAllForUser(stored.getUser().getUserId());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token already used or revoked");
        }

        if (stored.getExpiresAtUtc().isBefore(Instant.now())) {
            stored.revoke();
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expired");
        }

        stored.revoke();
        return issueTokenPair(stored.getUser());
    }

    @Transactional
    public void logout(LogoutRequest request) {
        String hash = JwtService.sha256(request.refreshToken());
        refreshTokenRepository.findByTokenHash(hash).ifPresent(RefreshTokenJpaEntity::revoke);
    }

    private TokenResponse issueTokenPair(AppUserJpaEntity user) {
        String accessToken = jwtService.generateAccessToken(user);
        String rawRefresh = jwtService.generateRefreshTokenValue();

        refreshTokenRepository.save(new RefreshTokenJpaEntity(
                user,
                JwtService.sha256(rawRefresh),
                jwtService.getRefreshExpiry()));

        return new TokenResponse(accessToken, rawRefresh, "Bearer", jwtService.getAccessExpirationSeconds());
    }
}