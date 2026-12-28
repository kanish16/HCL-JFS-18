package com.bloodbank.bloodbankdonormanagementsystem.security;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUserJpaEntity, Long> {
    Optional<AppUserJpaEntity> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
}