package com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa;

import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.DonorJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataDonorRepository extends JpaRepository<DonorJpaEntity, String> {
    List<DonorJpaEntity> findByBloodGroupIgnoreCase(String bloodGroup);
    Page<DonorJpaEntity> findByBloodGroupIgnoreCase(String bloodGroup, Pageable pageable);
    boolean existsByPhone(String phone);
}