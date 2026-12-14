package com.ecobite.foodservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Verification fields from partner-service GET /api/partners/{id}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PartnerVerification(Long partnerId, String partnerType, String verificationStatus) {
    public boolean verified() {
        return "VERIFIED".equals(verificationStatus);
    }
}
