package com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa;

import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.UnitIssuanceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataUnitIssuanceRepository extends JpaRepository<UnitIssuanceJpaEntity, String> {
    boolean existsByBloodUnit_Barcode(String unitBarcode);
}