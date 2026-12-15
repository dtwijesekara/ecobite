package com.ecobite.foodservice.client;

import com.ecobite.foodservice.model.FoodCategory;

/** Payload sent to impact-service when a claim is completed. */
public record ImpactRequest(Long claimId, Long donorId, Long charityId, FoodCategory category, double weightKg) {
}
