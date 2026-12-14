package com.ecobite.foodservice.service;

import com.ecobite.foodservice.client.PartnerClient;
import com.ecobite.foodservice.client.PartnerVerification;
import com.ecobite.foodservice.dto.ListingRequest;
import com.ecobite.foodservice.dto.ListingResponse;
import com.ecobite.foodservice.exception.FoodExceptions.DonorNotVerifiedException;
import com.ecobite.foodservice.exception.FoodExceptions.ListingNotAvailableException;
import com.ecobite.foodservice.exception.FoodExceptions.ListingNotFoundException;
import com.ecobite.foodservice.model.FoodCategory;
import com.ecobite.foodservice.model.FoodListing;
import com.ecobite.foodservice.model.ListingStatus;
import com.ecobite.foodservice.repository.FoodListingRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ListingService {

    private final FoodListingRepository repository;
    private final PartnerClient partnerClient;

    public ListingResponse create(ListingRequest request) {
        requireVerifiedDonor(request.donorId());
        FoodListing listing = FoodListing.builder()
                .donorId(request.donorId())
                .foodTitle(request.foodTitle())
                .category(request.category())
                .weightKg(request.weightKg())
                .expiryTime(request.expiryTime())
                .status(ListingStatus.AVAILABLE)
                .build();
        return ListingResponse.from(repository.save(listing));
    }

    public List<ListingResponse> findAll() {
        return repository.findAll().stream().map(ListingResponse::from).toList();
    }

    public ListingResponse findById(Long id) {
        return ListingResponse.from(getOrThrow(id));
    }

    /** Only listings nobody has reserved yet can be edited. */
    public ListingResponse update(Long id, ListingRequest request) {
        FoodListing listing = getOrThrow(id);
        requireStatus(listing, ListingStatus.AVAILABLE, "edited");
        if (!listing.getDonorId().equals(request.donorId())) {
            throw new ListingNotAvailableException("Listing donor cannot be changed");
        }
        requireVerifiedDonor(request.donorId());
        listing.setFoodTitle(request.foodTitle());
        listing.setCategory(request.category());
        listing.setWeightKg(request.weightKg());
        listing.setExpiryTime(request.expiryTime());
        return ListingResponse.from(repository.save(listing));
    }

    /** Reserved/collected listings are tied to a claim and must be kept. */
    public void delete(Long id) {
        FoodListing listing = getOrThrow(id);
        if (listing.getStatus() != ListingStatus.AVAILABLE && listing.getStatus() != ListingStatus.EXPIRED) {
            throw new ListingNotAvailableException(
                    "Listing " + id + " is " + listing.getStatus() + " and cannot be deleted");
        }
        repository.delete(listing);
    }

    /** Claimable food only: AVAILABLE and not past its expiry time. Both filters are optional. */
    public List<ListingResponse> search(FoodCategory category, Double maxWeight) {
        return repository.findByStatusAndExpiryTimeAfter(ListingStatus.AVAILABLE, LocalDateTime.now()).stream()
                .filter(l -> category == null || l.getCategory() == category)
                .filter(l -> maxWeight == null || l.getWeightKg() <= maxWeight)
                .map(ListingResponse::from)
                .toList();
    }

    /** Flags AVAILABLE listings whose expiry time has passed so they stop showing as claimable. */
    @Scheduled(fixedRate = 60_000)
    public void expireStaleListings() {
        List<FoodListing> stale = repository.findByStatusAndExpiryTimeBefore(ListingStatus.AVAILABLE, LocalDateTime.now());
        for (FoodListing listing : stale) {
            listing.setStatus(ListingStatus.EXPIRED);
            try {
                repository.save(listing);
            } catch (RuntimeException e) {
                // e.g. a charity reserved it a moment ago (optimistic lock); next run re-checks
                log.debug("Skipped expiring listing {}: {}", listing.getId(), e.getMessage());
            }
        }
    }

    private FoodListing getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new ListingNotFoundException(id));
    }

    private void requireStatus(FoodListing listing, ListingStatus required, String action) {
        if (listing.getStatus() != required) {
            throw new ListingNotAvailableException(
                    "Listing " + listing.getId() + " is " + listing.getStatus() + " and cannot be " + action);
        }
    }

    private void requireVerifiedDonor(Long donorId) {
        PartnerVerification verification = partnerClient.verify(donorId);
        if (!verification.verified() || !"DONOR".equals(verification.partnerType())) {
            throw new DonorNotVerifiedException("Donor " + donorId + " must be a verified DONOR");
        }
    }
}
