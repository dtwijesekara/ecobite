package com.ecobite.partnerservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "donor_details")
@Getter
@Setter
public class DonorDetails {

    @Id
    private Long partnerId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "partner_id")
    private Partner partner;

    @Column(name = "business_type", length = 50)
    private String businessType;

    @Column(name = "hygiene_rating")
    private Double hygieneRating;
}