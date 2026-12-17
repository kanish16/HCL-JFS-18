package com.bloodbank.bloodbankdonormanagementsystem.persistence.adapter;

import com.bloodbank.bloodbankdonormanagementsystem.model.Donor;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.DonorJpaEntity;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa.SpringDataDonorRepository;
import com.bloodbank.bloodbankdonormanagementsystem.repository.CrudRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

// [CONCEPT: Repository Adapter] Adapts Spring Data JPA to the generic domain repository contract.
@Repository
@Profile("postgres")
public class JpaDonorRepositoryAdapter implements CrudRepository<Donor, String> {

    private final SpringDataDonorRepository jpaRepository;
    private final Clock clock;

    public JpaDonorRepositoryAdapter(SpringDataDonorRepository jpaRepository, Clock clock) {
        this.jpaRepository = jpaRepository;
        this.clock = clock;
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }
    @Override
    public boolean existsById(String id) {
        return jpaRepository.existsById(id);
    }
    @Override
    public Donor save(Donor donor) {
        Instant nowUtc = Instant.now(clock);
        DonorJpaEntity entity = jpaRepository.findById(donor.getDonorId())
                .map(existing -> {
                    existing.updateFromDomain(donor, nowUtc);
                    return existing;
                })
                .orElseGet(() -> DonorJpaEntity.fromDomain(donor, nowUtc));
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<Donor> findById(String id) {
        return jpaRepository.findById(id).map(DonorJpaEntity::toDomain);
    }

    @Override
    public List<Donor> findAll() {
        return jpaRepository.findAll().stream()
                .map(DonorJpaEntity::toDomain)
                .toList();
    }

    @Override
    public boolean deleteById(String id) {
        if (!jpaRepository.existsById(id)) {
            return false;
        }
        jpaRepository.deleteById(id);
        return true;
    }
}