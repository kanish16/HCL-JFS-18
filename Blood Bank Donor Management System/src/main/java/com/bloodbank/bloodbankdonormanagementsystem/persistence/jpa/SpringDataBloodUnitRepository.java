package com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa;

import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.BloodUnitJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataBloodUnitRepository extends JpaRepository<BloodUnitJpaEntity, String> {
    List<BloodUnitJpaEntity> findByDonorIdOrderByCollectionDateDesc(String donorId);
}