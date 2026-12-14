package com.ecobite.impactservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "impact_records",
    uniqueConstraints = @UniqueConstraint(name = "uk_impact_claim_id", columnNames = "claim_id")
)
public class ImpactRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "claim_id", nullable = false, unique = true)
    private Long claimId;

    @Column(name = "donor_id", nullable = false)
    private Long donorId;

    @Column(name = "charity_id", nullable = false)
    private Long charityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 32)
    private FoodCategory category;

    @Column(name = "weight_kg", nullable = false)
    private Double weightKg;

    @Column(name = "estimated_co2e_kg", nullable = false)
    private Double estimatedCo2eKg;

    @Column(name = "estimated_meals", nullable = false)
    private Double estimatedMeals;

    @Column(name = "factor_version", nullable = false, length = 64)
    private String factorVersion;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    protected ImpactRecord() {
    }

    public ImpactRecord(
            Long claimId,
            Long donorId,
            Long charityId,
            FoodCategory category,
            Double weightKg,
            Double estimatedCo2eKg,
            Double estimatedMeals,
            String factorVersion,
            LocalDateTime recordedAt) {
        this.claimId = claimId;
        this.donorId = donorId;
        this.charityId = charityId;
        this.category = category;
        this.weightKg = weightKg;
        this.estimatedCo2eKg = estimatedCo2eKg;
        this.estimatedMeals = estimatedMeals;
        this.factorVersion = factorVersion;
        this.recordedAt = recordedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getClaimId() {
        return claimId;
    }

    public Long getDonorId() {
        return donorId;
    }

    public Long getCharityId() {
        return charityId;
    }

    public FoodCategory getCategory() {
        return category;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public Double getEstimatedCo2eKg() {
        return estimatedCo2eKg;
    }

    public Double getEstimatedMeals() {
        return estimatedMeals;
    }

    public String getFactorVersion() {
        return factorVersion;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
