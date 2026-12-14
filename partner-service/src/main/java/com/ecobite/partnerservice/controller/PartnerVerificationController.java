package com.ecobite.partnerservice.controller;

import com.ecobite.partnerservice.entity.Partner;
import com.ecobite.partnerservice.service.PartnerVerificationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import java.util.List;

@RestController
@RequestMapping("/api/admin/partners")
public class PartnerVerificationController {

    private final PartnerVerificationService verificationService;
    @Value("${ecobite.admin-key:}")
    private String adminKey;

    private void requireAdmin(String supplied) {
        if (adminKey == null || adminKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Admin key not configured");
        }
        if (supplied == null || !MessageDigest.isEqual(adminKey.getBytes(StandardCharsets.UTF_8),
                supplied.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }

    public PartnerVerificationController(
            PartnerVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    // Get all pending partners
    @GetMapping("/pending")
    public List<Partner> getPendingPartners(@RequestHeader(value = "X-Admin-Key", required = false) String key) {
        requireAdmin(key);
        return verificationService.getPendingPartners();
    }

    // Approve a partner
    @PutMapping("/{partnerId}/approve")
    public Partner approvePartner(@PathVariable Long partnerId,
                                  @RequestHeader(value = "X-Admin-Key", required = false) String key) {
        requireAdmin(key);
        return verificationService.approvePartner(partnerId);
    }

    // Reject a partner
    @PutMapping("/{partnerId}/reject")
    public Partner rejectPartner(
            @PathVariable Long partnerId,
            @RequestParam String reason,
            @RequestHeader(value = "X-Admin-Key", required = false) String key) {
        requireAdmin(key);
        return verificationService.rejectPartner(partnerId, reason);
    }
}
