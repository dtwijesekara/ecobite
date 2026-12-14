package com.ecobite.partnerservice.repository;

import com.ecobite.partnerservice.entity.Partner;
import com.ecobite.partnerservice.entity.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartnerRepository extends JpaRepository<Partner, Long> {

    boolean existsByEmail(String email);

    List<Partner> findByVerificationStatus(VerificationStatus status);
}