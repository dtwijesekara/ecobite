package com.ecobite.foodservice.dto;

import jakarta.validation.constraints.NotNull;

public record ClaimRequest(@NotNull @jakarta.validation.constraints.Positive Long listingId, @NotNull @jakarta.validation.constraints.Positive Long charityId) {
}
