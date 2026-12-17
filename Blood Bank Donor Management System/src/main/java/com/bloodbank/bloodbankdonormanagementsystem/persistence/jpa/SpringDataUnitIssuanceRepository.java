package com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa;

import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.UnitIssuanceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Application component: small, focused class or interface owned by this package.
 */

public interface SpringDataUnitIssuanceRepository extends JpaRepository<UnitIssuanceJpaEntity, String> {
    boolean existsByBloodUnit_Barcode(String unitBarcode);
}