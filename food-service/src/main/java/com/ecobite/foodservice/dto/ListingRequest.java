package com.ecobite.foodservice.dto;

import com.ecobite.foodservice.model.FoodCategory;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record ListingRequest(
        @NotNull @Positive Long donorId,
        @NotBlank @jakarta.validation.constraints.Size(max = 255) String foodTitle,
        @NotNull FoodCategory category,
        @Positive double weightKg,
        @NotNull @Future LocalDateTime expiryTime) {
}
