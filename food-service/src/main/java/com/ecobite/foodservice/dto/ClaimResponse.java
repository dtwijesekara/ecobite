package com.ecobite.foodservice.dto;

import com.ecobite.foodservice.client.PartnerContact;
import com.ecobite.foodservice.model.RescueClaim;
import java.time.LocalDateTime;

/** donorName/donorPhone/donorAddress are filled when a claim is created, so the charity can contact the donor. */
public record ClaimResponse(
        Long id,
        Long listingId,
        Long charityId,
        LocalDateTime claimedAt,
        String pickupCode,
        boolean completed,
        String donorName,
        String donorPhone,
        String donorAddress) {

    public static ClaimResponse from(RescueClaim c) {
        return new ClaimResponse(c.getId(), c.getListingId(), c.getCharityId(), c.getClaimedAt(),
                c.getPickupCode(), c.isCompleted(), null, null, null);
    }

    public static ClaimResponse from(RescueClaim c, PartnerContact donor) {
        return new ClaimResponse(c.getId(), c.getListingId(), c.getCharityId(), c.getClaimedAt(),
                c.getPickupCode(), c.isCompleted(), donor.name(), donor.phone(), donor.address());
    }
}
