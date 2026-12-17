package com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa;

import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.BloodUnitJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
/**
 * DB pagination and sorting: Pageable provides page limits and sort order; Page<T> returns data plus page metadata.
 */

// [CONCEPT: DB Pagination & Sorting] Pageable adds LIMIT/OFFSET and ORDER BY; Page<T> returns rows plus page metadata.
public interface SpringDataBloodUnitRepository extends JpaRepository<BloodUnitJpaEntity, String> {

    List<BloodUnitJpaEntity> findByDonorIdOrderByCollectionDateDesc(String donorId);

    Page<BloodUnitJpaEntity> findByStatusIgnoreCase(String status, Pageable pageable);

    Page<BloodUnitJpaEntity> findByBloodGroupIgnoreCaseAndStatusIgnoreCase(
            String bloodGroup,
            String status,
            Pageable pageable);

    @Query("""
        SELECT u FROM BloodUnitJpaEntity u
        WHERE (:bloodGroup IS NULL OR LOWER(u.bloodGroup) = LOWER(:bloodGroup))
          AND (:status IS NULL OR LOWER(u.status) = LOWER(:status))
    """)
    Page<BloodUnitJpaEntity> findInventory(
            @Param("bloodGroup") String bloodGroup,
            @Param("status") String status,
            Pageable pageable);
}