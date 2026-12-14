package com.ecobite.partnerservice.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "charity_details")
@Getter
@Setter
public class CharityDetails {

    @Id
    private Long partnerId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "partner_id")
    @JsonIgnore
    private Partner partner;

    @Column(name = "registration_number", length = 100)
    private String registrationNumber;

    @Column(name = "service_area", length = 100)
    private String serviceArea;

    @Column(name = "capacity")
    private Integer capacity;
}
