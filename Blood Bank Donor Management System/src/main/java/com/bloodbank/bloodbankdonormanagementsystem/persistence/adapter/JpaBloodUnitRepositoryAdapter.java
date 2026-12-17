package com.bloodbank.bloodbankdonormanagementsystem.persistence.adapter;

import com.bloodbank.bloodbankdonormanagementsystem.model.BloodUnit;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.BloodUnitJpaEntity;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa.SpringDataBloodUnitRepository;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("postgres")
/**
 * Application component: small, focused class or interface owned by this package.
 */
// [CONCEPT: Separation of Concerns] This adapter converts domain units to JPA entities and hides PostgreSQL details.
public class JpaBloodUnitRepositoryAdapter implements CrudRepository<BloodUnit, String> {

    private final SpringDataBloodUnitRepository jpaRepository;
    private final Clock clock;

    public JpaBloodUnitRepositoryAdapter(SpringDataBloodUnitRepository jpaRepository, Clock clock) {
        this.jpaRepository = jpaRepository;
        this.clock = clock;
    }
    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public boolean existsById(String barcode) {
        return jpaRepository.existsById(barcode);
    }
    @Override
    public BloodUnit save(BloodUnit unit) {
        BloodUnitJpaEntity entity = BloodUnitJpaEntity.fromDomain(unit, Instant.now(clock));
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<BloodUnit> findById(String barcode) {
        return jpaRepository.findById(barcode).map(BloodUnitJpaEntity::toDomain);
    }

    @Override
    public List<BloodUnit> findAll() {
        return jpaRepository.findAll().stream()
                .map(BloodUnitJpaEntity::toDomain)
                .toList();
    }

    @Override
    public boolean deleteById(String barcode) {
        if (!jpaRepository.existsById(barcode)) {
            return false;
        }
        jpaRepository.deleteById(barcode);
        return true;
    }
}