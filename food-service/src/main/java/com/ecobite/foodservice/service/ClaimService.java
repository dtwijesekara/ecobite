package com.ecobite.foodservice.service;

import com.ecobite.foodservice.client.ImpactClient;
import com.ecobite.foodservice.client.ImpactRequest;
import com.ecobite.foodservice.client.PartnerClient;
import com.ecobite.foodservice.client.PartnerContact;
import com.ecobite.foodservice.client.PartnerVerification;
import com.ecobite.foodservice.dto.ClaimRequest;
import com.ecobite.foodservice.dto.ClaimResponse;
import com.ecobite.foodservice.exception.FoodExceptions.ClaimNotFoundException;
import com.ecobite.foodservice.exception.FoodExceptions.DonorNotVerifiedException;
import com.ecobite.foodservice.exception.FoodExceptions.FoodExpiredException;
import com.ecobite.foodservice.exception.FoodExceptions.ListingNotAvailableException;
import com.ecobite.foodservice.exception.FoodExceptions.ListingNotFoundException;
import com.ecobite.foodservice.model.FoodListing;
import com.ecobite.foodservice.model.ListingStatus;
import com.ecobite.foodservice.model.RescueClaim;
import com.ecobite.foodservice.repository.FoodListingRepository;
import com.ecobite.foodservice.repository.RescueClaimRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RescueClaimRepository claimRepository;
    private final FoodListingRepository listingRepository;
    private final PartnerClient partnerClient;
    private final ImpactClient impactClient;

    /**
     * A charity claims a listing: the listing must exist, be unexpired and AVAILABLE, and the charity
     * must be a verified partner. The listing is then RESERVED and a pickup code is issued.
     */
    @Transactional
    public ClaimResponse claim(ClaimRequest request) {
        FoodListing listing = listingRepository.findById(request.listingId())
                .orElseThrow(() -> new ListingNotFoundException(request.listingId()));

        requireClaimable(listing);

        PartnerVerification charity = partnerClient.verify(request.charityId());
        if (!charity.verified() || !"CHARITY".equals(charity.partnerType())) {
            throw new DonorNotVerifiedException("Charity " + request.charityId() + " must be a verified CHARITY");
        }

        // Look up the donor's contact before reserving, so a failure here never leaves food reserved.
        PartnerContact donor = partnerClient.getContact(listing.getDonorId());

        requireClaimable(listing); // A remote lookup may take time.

        // The version check on this save is what stops two charities reserving the same listing.
        listing.setStatus(ListingStatus.RESERVED);
        try {
            listingRepository.saveAndFlush(listing); // Check the version before inserting the claim
        } catch (OptimisticLockingFailureException e) {
            throw new ListingNotAvailableException("Listing " + listing.getId() + " was just claimed by someone else");
        }

        RescueClaim claim = RescueClaim.builder()
                .listingId(listing.getId())
                .charityId(request.charityId())
                .claimedAt(LocalDateTime.now())
                .pickupCode(newPickupCode())
                .completed(false)
                .build();
        return ClaimResponse.from(claimRepository.save(claim), donor);
    }

    /**
     * Pickup done: lock and update the listing inside the transaction, record impact, then complete the claim.
     * Impact recording is idempotent per claim id, so if anything after it fails the call can be retried.
     * Completing an already completed claim just returns it (no duplicate impact).
     */
    @Transactional
    public ClaimResponse complete(Long claimId, String pickupCode) {
        RescueClaim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ClaimNotFoundException(claimId));
        if (pickupCode == null || !pickupCode.equals(claim.getPickupCode())) {
            throw new DonorNotVerifiedException("Incorrect pickup code");
        }
        if (claim.isCompleted()) {
            return ClaimResponse.from(claim);
        }

        FoodListing listing = listingRepository.findById(claim.getListingId())
                .orElseThrow(() -> new ListingNotFoundException(claim.getListingId()));

        if (!listing.getExpiryTime().isAfter(LocalDateTime.now())) {
            throw new FoodExpiredException("Listing " + listing.getId() + " has expired");
        }
        if (listing.getStatus() != ListingStatus.RESERVED) {
            throw new ListingNotAvailableException("Listing is not reserved");
        }
        // Flush the optimistic lock first; the local transaction rolls back on remote failure.
        listing.setStatus(ListingStatus.COLLECTED);
        listingRepository.saveAndFlush(listing);

        impactClient.record(new ImpactRequest(claim.getId(), listing.getDonorId(), claim.getCharityId(),
                listing.getCategory(), listing.getWeightKg()));

        claim.setCompleted(true);
        return ClaimResponse.from(claimRepository.save(claim));
    }

    private void requireClaimable(FoodListing listing) {
        LocalDateTime now = LocalDateTime.now();
        if (listing.getStatus() == ListingStatus.AVAILABLE && !listing.getExpiryTime().isAfter(now)) {
            // The scheduler persists EXPIRED; do not write a status in a failing transaction.
            throw new FoodExpiredException("Listing " + listing.getId() + " has expired");
        }
        if (listing.getStatus() == ListingStatus.EXPIRED) {
            throw new FoodExpiredException("Listing " + listing.getId() + " has expired");
        }
        if (listing.getStatus() != ListingStatus.AVAILABLE) {
            throw new ListingNotAvailableException(
                    "Listing " + listing.getId() + " is " + listing.getStatus() + " and cannot be claimed");
        }
    }

    private static String newPickupCode() {
        return String.format("%04d", RANDOM.nextInt(10_000));
    }
}
