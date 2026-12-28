package com.bloodbank.bloodbankdonormanagementsystem.security;

import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "refresh_tokens")
public class RefreshTokenJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "token_id")
    private Long tokenId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUserJpaEntity user;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64, columnDefinition = "CHAR(64)")
    @JdbcTypeCode(SqlTypes.CHAR)
    private String tokenHash;

    @Column(name = "expires_at_utc", nullable = false)
    private Instant expiresAtUtc;

    @Column(nullable = false)
    private boolean revoked = false;


    protected RefreshTokenJpaEntity() {}

    public RefreshTokenJpaEntity(AppUserJpaEntity user, String tokenHash, Instant expiresAtUtc) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiresAtUtc = expiresAtUtc;
    }

    public AppUserJpaEntity getUser() { return user; }
    public String getTokenHash() { return tokenHash; }
    public Instant getExpiresAtUtc() { return expiresAtUtc; }
    public boolean isRevoked() { return revoked; }
    public void revoke() { this.revoked = true; }
}