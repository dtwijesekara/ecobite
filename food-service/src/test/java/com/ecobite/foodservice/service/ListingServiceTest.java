package com.ecobite.foodservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ecobite.foodservice.client.PartnerClient;
import com.ecobite.foodservice.client.PartnerVerification;
import com.ecobite.foodservice.dto.ListingRequest;
import com.ecobite.foodservice.dto.ListingResponse;
import com.ecobite.foodservice.exception.FoodExceptions.DonorNotFoundException;
import com.ecobite.foodservice.exception.FoodExceptions.DonorNotVerifiedException;
import com.ecobite.foodservice.exception.FoodExceptions.ListingNotAvailableException;
import com.ecobite.foodservice.model.FoodCategory;
import com.ecobite.foodservice.model.FoodListing;
import com.ecobite.foodservice.model.ListingStatus;
import com.ecobite.foodservice.repository.FoodListingRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ListingServiceTest {

    private final FoodListingRepository repository = mock(FoodListingRepository.class);
    private final PartnerClient partners = mock(PartnerClient.class);
    private final ListingService service = new ListingService(repository, partners);

    private final LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);

    @BeforeEach
    void setUp() {
        // like the database: a new row gets id 1, an existing one keeps its id
        when(repository.save(any())).thenAnswer(c -> {
            FoodListing saved = c.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(1L);
            }
            return saved;
        });
    }

    private ListingRequest request(Long donorId) {
        return new ListingRequest(donorId, "Sourdough", FoodCategory.BAKED_GOODS, 4.5, tomorrow);
    }

    @Test
    void createStoresAvailableListingForVerifiedDonor() {
        when(partners.verify(7L)).thenReturn(new PartnerVerification(7L, "DONOR", "VERIFIED"));

        ListingResponse response = service.create(request(7L));

        assertEquals(1L, response.id());
        assertEquals(7L, response.donorId());
        assertEquals(ListingStatus.AVAILABLE, response.status());
    }

    @Test
    void createRejectsUnverifiedDonor() {
        when(partners.verify(7L)).thenReturn(new PartnerVerification(7L, "DONOR", "PENDING"));

        assertThrows(DonorNotVerifiedException.class, () -> service.create(request(7L)));
        verify(repository, never()).save(any());
    }

    @Test
    void createPropagatesUnknownDonor() {
        when(partners.verify(7L)).thenThrow(new DonorNotFoundException("Partner not found: 7"));

        assertThrows(DonorNotFoundException.class, () -> service.create(request(7L)));
    }

    @Test
    void reservedListingCannotBeEditedOrDeleted() {
        FoodListing reserved = FoodListing.builder().id(5L).donorId(7L).status(ListingStatus.RESERVED).build();
        when(repository.findById(5L)).thenReturn(Optional.of(reserved));

        assertThrows(ListingNotAvailableException.class, () -> service.update(5L, request(7L)));
        assertThrows(ListingNotAvailableException.class, () -> service.delete(5L));
    }

    @Test
    void searchFiltersByCategoryAndMaxWeight() {
        FoodListing bread = FoodListing.builder().id(1L).category(FoodCategory.BAKED_GOODS).weightKg(3).build();
        FoodListing heavyBread = FoodListing.builder().id(2L).category(FoodCategory.BAKED_GOODS).weightKg(30).build();
        FoodListing soup = FoodListing.builder().id(3L).category(FoodCategory.CANNED).weightKg(2).build();
        when(repository.findByStatusAndExpiryTimeAfter(any(), any())).thenReturn(List.of(bread, heavyBread, soup));

        List<ListingResponse> result = service.search(FoodCategory.BAKED_GOODS, 10.0);

        assertEquals(List.of(1L), result.stream().map(ListingResponse::id).toList());
        assertEquals(3, service.search(null, null).size());
    }

    @Test
    void expireStaleListingsMarksThemExpired() {
        FoodListing stale = FoodListing.builder().id(9L).status(ListingStatus.AVAILABLE).build();
        when(repository.findByStatusAndExpiryTimeBefore(any(), any())).thenReturn(List.of(stale));

        service.expireStaleListings();

        assertEquals(ListingStatus.EXPIRED, stale.getStatus());
        verify(repository).save(stale);
    }
    @Test
    void charityCannotCreateListing() {
        when(partners.verify(7L)).thenReturn(new PartnerVerification(7L, "CHARITY", "VERIFIED"));
        assertThrows(DonorNotVerifiedException.class, () -> service.create(request(7L)));
        verify(repository, never()).save(any());
    }
}
