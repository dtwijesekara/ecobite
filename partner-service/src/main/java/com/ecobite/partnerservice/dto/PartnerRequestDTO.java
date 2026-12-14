package com.ecobite.partnerservice.dto;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PartnerRequestDTO {
    @NotBlank @Size(max = 100) private String name;
    @Email @NotBlank @Size(max = 100) private String email;
    @Size(max = 20) private String phone;
    @Size(max = 255) private String address;

    // Donor
    @Size(max = 50) private String businessType;
    @PositiveOrZero private Double hygieneRating;

    // Charity
    @Size(max = 100) private String registrationNumber;
    @Size(max = 100) private String serviceArea;
    @PositiveOrZero private Integer capacity;
}