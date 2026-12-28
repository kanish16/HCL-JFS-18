package com.bloodbank.bloodbankdonormanagementsystem.security;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "app_users")
public class AppUserJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, unique = true, length = 60)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 120)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "donor_id", length = 30)
    private String donorId;

    @Column(name = "hospital_name", length = 120)
    private String hospitalName;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc = Instant.now();

    protected AppUserJpaEntity() {}

    public AppUserJpaEntity(String username, String passwordHash, Role role, String donorId, String hospitalName) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.donorId = donorId;
        this.hospitalName = hospitalName;
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public String getDonorId() { return donorId; }
    public String getHospitalName() { return hospitalName; }
    public boolean isEnabled() { return enabled; }
}