package com.ecobite.partnerservice.service;

import com.ecobite.partnerservice.entity.Partner;
import com.ecobite.partnerservice.entity.VerificationStatus;
import com.ecobite.partnerservice.repository.PartnerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ecobite.partnerservice.exception.ResourceNotFoundException;


import java.time.LocalDateTime;
import java.util.List;

@Service
public class PartnerVerificationService {

    private final PartnerRepository partnerRepository;

    public PartnerVerificationService(PartnerRepository partnerRepository) {
        this.partnerRepository = partnerRepository;
    }

    // Get all pending partners
    public List<Partner> getPendingPartners() {
        return partnerRepository.findByVerificationStatus(
                VerificationStatus.PENDING
        );
    }

    // Approve a partner
    @Transactional
    public Partner approvePartner(Long partnerId) {

        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found"));

        partner.setVerificationStatus(VerificationStatus.VERIFIED);
        partner.setVerifiedAt(LocalDateTime.now());
        partner.setVerificationReason(null);

        return partnerRepository.save(partner);
    }

    // Reject a partner
    @Transactional
    public Partner rejectPartner(Long partnerId, String reason) {

        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found"));

        partner.setVerificationStatus(VerificationStatus.REJECTED);
        partner.setVerifiedAt(null);
        partner.setVerificationReason(reason);

        return partnerRepository.save(partner);
    }
}
