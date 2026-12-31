package com.example.booksapi.service;

import com.example.booksapi.dto.AuthResponse;
import com.example.booksapi.dto.LoginRequest;
import com.example.booksapi.dto.RefreshRequest;
import com.example.booksapi.entity.RefreshTokenEntity;
import com.example.booksapi.entity.UserEntity;
import com.example.booksapi.repository.RefreshTokenRepository;
import com.example.booksapi.repository.UserRepository;
import com.example.booksapi.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final long refreshTokenExpirationMs;

    public AuthService(AuthenticationManager authenticationManager,
                       UserDetailsService userDetailsService,
                       UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       JwtService jwtService,
                       @Value("${jwt.refresh-token-expiration-ms}") long refreshTokenExpirationMs) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (BadCredentialsException ex) {
            logger.warn("Login rejected reason=invalid_credentials");
            throw ex;
        }

        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String accessToken = jwtService.generateAccessToken(userDetails);
        RefreshTokenEntity refreshToken = createRefreshToken(user);
        logger.info("Login succeeded");

        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                refreshToken.getToken()
        );
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        RefreshTokenEntity stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> {
                    logger.warn("Refresh rejected reason=unknown_token");
                    return new BadCredentialsException("Invalid refresh token");
                });

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            logger.warn("Refresh rejected reason=expired_or_revoked");
            throw new BadCredentialsException("Refresh token expired or revoked. Please log in again.");
        }

        // Rotate refresh token: revoke old one and issue a new pair
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        UserEntity user = stored.getUser();
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String newAccessToken = jwtService.generateAccessToken(userDetails);
        RefreshTokenEntity newRefreshToken = createRefreshToken(user);
        logger.info("Token pair refreshed");

        return new AuthResponse(
                "Bearer",
                newAccessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                newRefreshToken.getToken()
        );
    }

    @Transactional
    public void logout(RefreshRequest request) {
        refreshTokenRepository.findByToken(request.refreshToken()).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
        logger.info("Logout completed");
    }

    private RefreshTokenEntity createRefreshToken(UserEntity user) {
        RefreshTokenEntity token = new RefreshTokenEntity(
                UUID.randomUUID().toString(),
                user,
                Instant.now().plusMillis(refreshTokenExpirationMs)
        );
        return refreshTokenRepository.save(token);
    }
}