package com.ecobite.impactservice.dto;

public record ImpactSummaryResponse(
        long totalClaims,
        double totalWeightKg,
        double totalEstimatedCo2eKg,
        double totalEstimatedMeals
) {
}
