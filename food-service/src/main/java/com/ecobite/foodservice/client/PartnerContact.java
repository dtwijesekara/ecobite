package com.ecobite.foodservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Contact details from partner-service GET /api/partners/{id} (other fields in the response are ignored). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PartnerContact(Long partnerId, String name, String phone, String address) {
}
