package com.ecobite.foodservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.ecobite.foodservice.exception.FoodExceptions.ServiceUnavailableException;
import com.ecobite.foodservice.model.FoodCategory;
import com.ecobite.foodservice.model.FoodListing;
import com.ecobite.foodservice.model.ListingStatus;
import com.ecobite.foodservice.model.RescueClaim;
import com.ecobite.foodservice.repository.FoodListingRepository;
import com.ecobite.foodservice.repository.RescueClaimRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;

class ClaimServiceTest {

    private final RescueClaimRepository claims = mock(RescueClaimRepository.class);
    private final FoodListingRepository listings = mock(FoodListingRepository.class);
    private final PartnerClient partners = mock(PartnerClient.class);
    private final ImpactClient impact = mock(ImpactClient.class);
    private final ClaimService service = new ClaimService(claims, listings, partners, impact);

    private FoodListing listing;

    @BeforeEach
    void setUp() {
        listing = FoodListing.builder().id(10L).donorId(1L).foodTitle("Bread").category(FoodCategory.BAKED_GOODS)
                .weightKg(5.0).expiryTime(LocalDateTime.now().plusHours(3)).status(ListingStatus.AVAILABLE).build();
        when(listings.findById(10L)).thenReturn(Optional.of(listing));
        when(listings.saveAndFlush(any())).thenAnswer(c -> c.getArgument(0));
        // like the database: a new claim gets id 100
        when(claims.save(any())).thenAnswer(c -> {
            RescueClaim saved = c.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(100L);
            }
            return saved;
        });
        when(partners.verify(2L)).thenReturn(new PartnerVerification(2L, "CHARITY", "VERIFIED"));
        when(partners.getContact(1L)).thenReturn(new PartnerContact(1L, "Sunrise Bakery", "0771234567", "Colombo"));
    }

    @Test
    void claimReservesListingAndIssuesFourDigitPickupCode() {
        ClaimResponse response = service.claim(new ClaimRequest(10L, 2L));

        assertEquals(ListingStatus.RESERVED, listing.getStatus());
        assertEquals(100L, response.id());
        assertEquals(10L, response.listingId());
        assertEquals(2L, response.charityId());
        assertFalse(response.completed());
        assertTrue(response.pickupCode().matches("\\d{4}"));
        assertEquals("Sunrise Bakery", response.donorName());
        assertEquals("0771234567", response.donorPhone());
        assertEquals("Colombo", response.donorAddress());
    }

    @Test
    void claimOfUnknownListingIs404() {
        assertThrows(ListingNotFoundException.class, () -> service.claim(new ClaimRequest(404L, 2L)));
    }

    @Test
    void claimOfExpiredListingFails() {
        listing.setExpiryTime(LocalDateTime.now().minusMinutes(1));

        assertThrows(FoodExpiredException.class, () -> service.claim(new ClaimRequest(10L, 2L)));
        assertEquals(ListingStatus.AVAILABLE, listing.getStatus());
        verify(claims, never()).save(any());
    }

    @Test
    void claimOfAlreadyReservedListingIs409() {
        listing.setStatus(ListingStatus.RESERVED);

        assertThrows(ListingNotAvailableException.class, () -> service.claim(new ClaimRequest(10L, 2L)));
    }

    @Test
    void claimByUnverifiedCharityIsRejectedAndListingStaysAvailable() {
        when(partners.verify(3L)).thenReturn(new PartnerVerification(3L, "CHARITY", "PENDING"));

        assertThrows(DonorNotVerifiedException.class, () -> service.claim(new ClaimRequest(10L, 3L)));
        assertEquals(ListingStatus.AVAILABLE, listing.getStatus());
    }

    @Test
    void losingTheRaceAgainstAnotherCharityIs409() {
        when(listings.saveAndFlush(any())).thenThrow(new OptimisticLockingFailureException("stale"));

        assertThrows(ListingNotAvailableException.class, () -> service.claim(new ClaimRequest(10L, 2L)));
        verify(claims, never()).save(any());
    }

    @Test
    void completeRecordsImpactThenMarksEverythingDone() {
        listing.setStatus(ListingStatus.RESERVED);
        RescueClaim claim = RescueClaim.builder().id(100L).listingId(10L).charityId(2L).pickupCode("1234").build();
        when(claims.findById(100L)).thenReturn(Optional.of(claim));

        ClaimResponse response = service.complete(100L, "1234");

        assertTrue(response.completed());
        assertEquals(ListingStatus.COLLECTED, listing.getStatus());
        verify(impact).record(new ImpactRequest(100L, 1L, 2L, FoodCategory.BAKED_GOODS, 5.0));
    }

    @Test
    void completeIsIdempotent() {
        RescueClaim claim = RescueClaim.builder().id(100L).listingId(10L).charityId(2L).pickupCode("1234").completed(true).build();
        when(claims.findById(100L)).thenReturn(Optional.of(claim));

        assertTrue(service.complete(100L, "1234").completed());
        verify(impact, never()).record(any());
    }

    @Test
    void completeStaysOpenWhenImpactServiceIsDown() {
        listing.setStatus(ListingStatus.RESERVED);
        RescueClaim claim = RescueClaim.builder().id(100L).listingId(10L).charityId(2L).pickupCode("1234").build();
        when(claims.findById(100L)).thenReturn(Optional.of(claim));
        org.mockito.Mockito.doThrow(new ServiceUnavailableException("down")).when(impact).record(any());

        assertThrows(ServiceUnavailableException.class, () -> service.complete(100L, "1234"));
        assertFalse(claim.isCompleted());
        // Actual listing rollback requires a database integration test.
    }

    @Test
    void completeOfUnknownClaimIs404() {
        when(claims.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ClaimNotFoundException.class, () -> service.complete(7L, "1234"));
    }
    @Test
    void donorCannotClaimFood() {
        when(partners.verify(2L)).thenReturn(new PartnerVerification(2L, "DONOR", "VERIFIED"));
        assertThrows(DonorNotVerifiedException.class, () -> service.claim(new ClaimRequest(10L, 2L)));
        verify(claims, never()).save(any());
    }

    @Test
    void wrongPickupCodeCannotCompleteClaim() {
        RescueClaim claim = RescueClaim.builder().id(100L).listingId(10L).charityId(2L).pickupCode("1234").build();
        when(claims.findById(100L)).thenReturn(Optional.of(claim));
        assertThrows(DonorNotVerifiedException.class, () -> service.complete(100L, "9999"));
        verify(impact, never()).record(any());
    }
}
