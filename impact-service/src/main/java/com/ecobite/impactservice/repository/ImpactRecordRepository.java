package com.ecobite.impactservice.repository;

import com.ecobite.impactservice.entity.ImpactRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ImpactRecordRepository extends JpaRepository<ImpactRecord, Long> {

    Optional<ImpactRecord> findByClaimId(Long claimId);

    @Query("""
        SELECT COUNT(r),
               COALESCE(SUM(r.weightKg), 0.0),
               COALESCE(SUM(r.estimatedCo2eKg), 0.0),
               COALESCE(SUM(r.estimatedMeals), 0.0)
        FROM ImpactRecord r
        """)
    Object[] fetchSummaryAggregates();
}
