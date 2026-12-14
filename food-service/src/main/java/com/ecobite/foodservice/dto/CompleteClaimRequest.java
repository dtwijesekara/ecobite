package com.ecobite.foodservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CompleteClaimRequest(@NotBlank @Pattern(regexp = "[0-9]{4}") String pickupCode) {
}
