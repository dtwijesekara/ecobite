package com.ecobite.foodservice.client;

import com.ecobite.foodservice.exception.FoodExceptions.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Calls impact-service to record the CO2 saved / meals provided by a completed claim. */
@Component
public class ImpactClient {

    private final RestClient restClient;

    public ImpactClient(@Qualifier("impactRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /** Idempotent on the impact-service side (one record per claimId), so callers may safely retry. */
    public void record(ImpactRequest request) {
        try {
            restClient.post()
                    .uri("/api/impact/records")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException | IllegalStateException e) {
            throw new ServiceUnavailableException("Impact service is unavailable");
        }
    }
}
