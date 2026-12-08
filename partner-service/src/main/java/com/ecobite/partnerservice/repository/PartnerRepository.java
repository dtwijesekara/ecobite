package com.ecobite.partnerservice.repository;
import com.ecobite.partnerservice.entity.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PartnerRepository extends JpaRepository<Partner, Long> {
    boolean existsByEmail(String email);
}
