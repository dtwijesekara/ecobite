
package com.ecobite.partnerservice.dto;

import com.ecobite.partnerservice.entity.PartnerType;
import com.ecobite.partnerservice.entity.VerificationStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PartnerResponseDTO {

    private Long partnerId;
    private String name;
    private String email;
    private String phone;
    private String address;

    private PartnerType partnerType;

    private VerificationStatus verificationStatus;
    private LocalDateTime verifiedAt;
    private String verificationReason;

    private LocalDateTime createdAt;

    private String businessType;
    private Double hygieneRating;

    private String registrationNumber;
    private String serviceArea;
    private Integer capacity;
}
