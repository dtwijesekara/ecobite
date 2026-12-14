package com.ecobite.foodservice.client;

import com.ecobite.foodservice.exception.FoodExceptions.DonorNotFoundException;
import com.ecobite.foodservice.exception.FoodExceptions.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Calls partner-service. The only thing food-service needs from it: "does this partner exist, and is it verified?" */
@Component
public class PartnerClient {

    private final RestClient restClient;

    public PartnerClient(@Qualifier("partnerRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /** Name, phone and address of a partner, so a charity can contact the donor after reserving food. */
    public PartnerContact getContact(Long partnerId) {
        try {
            PartnerContact result = restClient.get()
                    .uri("/api/partners/{id}", partnerId)
                    .retrieve()
                    .body(PartnerContact.class);
            if (result == null || !partnerId.equals(result.partnerId())) {
                throw new ServiceUnavailableException("Partner service returned an empty response");
            }
            return result;
        } catch (HttpClientErrorException.NotFound e) {
            throw new DonorNotFoundException("Partner not found: " + partnerId);
        } catch (RestClientException | IllegalStateException e) {
            throw new ServiceUnavailableException("Partner service is unavailable");
        }
    }

    /**
     * @throws DonorNotFoundException      partner-service answered 404
     * @throws ServiceUnavailableException partner-service is down, unreachable, timed out or misbehaved
     */
    public PartnerVerification verify(Long partnerId) {
        try {
            PartnerVerification result = restClient.get()
                    .uri("/api/partners/{id}", partnerId)
                    .retrieve()
                    .body(PartnerVerification.class);
            if (result == null || !partnerId.equals(result.partnerId())) {
                throw new ServiceUnavailableException("Partner service returned an empty response");
            }
            return result;
        } catch (HttpClientErrorException.NotFound e) {
            throw new DonorNotFoundException("Partner not found: " + partnerId);
        } catch (RestClientException | IllegalStateException e) {
            // RestClientException: 5xx, connection refused, timeout. IllegalStateException: load balancer has no instance.
            throw new ServiceUnavailableException("Partner service is unavailable");
        }
    }
}
