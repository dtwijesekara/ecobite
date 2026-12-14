package com.ecobite.foodservice.client;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class PartnerClientTest {
    @Test
    void readsPartnerVerificationAndContactFromExistingEndpoint() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://partner-service");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        PartnerClient client = new PartnerClient(builder.build());
        String json = """
                {"partnerId":1,"partnerType":"DONOR","verificationStatus":"VERIFIED",
                 "name":"Bakery","phone":"0771234567","address":"Colombo","email":"test@example.org"}
                """;
        server.expect(requestTo("http://partner-service/api/partners/1"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://partner-service/api/partners/1"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
        PartnerVerification verification = client.verify(1L);
        assertEquals("DONOR", verification.partnerType());
        assertTrue(verification.verified());
        assertEquals("Bakery", client.getContact(1L).name());
        server.verify();
    }
}
