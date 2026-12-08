package com.ecobite.partnerservice.dto;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PartnerRequestDTO {
    @NotBlank private String name;
    @Email @NotBlank private String email;
    private String phone;
    private String address;

    // Donor
    private String businessType;
    private Double hygieneRating;

    // Charity
    private String registrationNumber;
    private String serviceArea;
    private Integer capacity;
}