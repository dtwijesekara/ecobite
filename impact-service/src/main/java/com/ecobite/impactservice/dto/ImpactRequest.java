package com.ecobite.impactservice.dto;

import com.ecobite.impactservice.entity.FoodCategory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ImpactRequest(
        @NotNull(message = "claimId is required")
        @Positive(message = "claimId must be positive")
        Long claimId,

        @NotNull(message = "donorId is required")
        @Positive(message = "donorId must be positive")
        Long donorId,

        @NotNull(message = "charityId is required")
        @Positive(message = "charityId must be positive")
        Long charityId,

        @NotNull(message = "category is required")
        FoodCategory category,

        @NotNull(message = "weightKg is required")
        @Positive(message = "weightKg must be positive")
        Double weightKg
) {
}
