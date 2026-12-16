package com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa;

import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.BloodUnitJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataBloodUnitRepository extends JpaRepository<BloodUnitJpaEntity, String> {
    List<BloodUnitJpaEntity> findByDonorIdOrderByCollectionDateDesc(String donorId);
    Page<BloodUnitJpaEntity> findByStatusIgnoreCase(String status, Pageable pageable);
    Page<BloodUnitJpaEntity> findByBloodGroupIgnoreCaseAndStatusIgnoreCase(String bloodGroup, String status, Pageable pageable);
}