package com.ecobite.impactservice.dto;

import com.ecobite.impactservice.entity.FoodCategory;
import java.time.LocalDateTime;

public record ImpactRecordResponse(
        Long id,
        Long claimId,
        Long donorId,
        Long charityId,
        FoodCategory category,
        Double weightKg,
        Double estimatedCo2eKg,
        Double estimatedMeals,
        String factorVersion,
        LocalDateTime recordedAt
) {
}
