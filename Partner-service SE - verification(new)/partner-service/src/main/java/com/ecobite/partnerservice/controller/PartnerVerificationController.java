package com.ecobite.partnerservice.controller;

import com.ecobite.partnerservice.entity.Partner;
import com.ecobite.partnerservice.service.PartnerVerificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/partners")
public class PartnerVerificationController {

    private final PartnerVerificationService verificationService;

    public PartnerVerificationController(
            PartnerVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    // Get all pending partners
    @GetMapping("/pending")
    public List<Partner> getPendingPartners() {
        return verificationService.getPendingPartners();
    }

    // Approve a partner
    @PutMapping("/{partnerId}/approve")
    public Partner approvePartner(@PathVariable Long partnerId) {
        return verificationService.approvePartner(partnerId);
    }

    // Reject a partner
    @PutMapping("/{partnerId}/reject")
    public Partner rejectPartner(
            @PathVariable Long partnerId,
            @RequestParam String reason) {
        return verificationService.rejectPartner(partnerId, reason);
    }
}
