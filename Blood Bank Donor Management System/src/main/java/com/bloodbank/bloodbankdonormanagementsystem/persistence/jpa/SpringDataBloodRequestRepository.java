package com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa;

import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.BloodRequestJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataBloodRequestRepository extends JpaRepository<BloodRequestJpaEntity, String> {
}