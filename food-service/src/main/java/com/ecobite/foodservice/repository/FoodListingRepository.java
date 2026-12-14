package com.ecobite.foodservice.repository;

import com.ecobite.foodservice.model.FoodListing;
import com.ecobite.foodservice.model.ListingStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodListingRepository extends JpaRepository<FoodListing, Long> {

    List<FoodListing> findByStatusAndExpiryTimeAfter(ListingStatus status, LocalDateTime time);

    List<FoodListing> findByStatusAndExpiryTimeBefore(ListingStatus status, LocalDateTime time);
}
