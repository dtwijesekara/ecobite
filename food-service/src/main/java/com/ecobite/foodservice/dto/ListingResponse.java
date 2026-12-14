package com.ecobite.foodservice.dto;

import com.ecobite.foodservice.model.FoodCategory;
import com.ecobite.foodservice.model.FoodListing;
import com.ecobite.foodservice.model.ListingStatus;
import java.time.LocalDateTime;

public record ListingResponse(
        Long id,
        Long donorId,
        String foodTitle,
        FoodCategory category,
        double weightKg,
        LocalDateTime expiryTime,
        ListingStatus status) {

    public static ListingResponse from(FoodListing l) {
        return new ListingResponse(l.getId(), l.getDonorId(), l.getFoodTitle(), l.getCategory(),
                l.getWeightKg(), l.getExpiryTime(), l.getStatus());
    }
}
