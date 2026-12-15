package com.ecobite.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
class GatewayApplicationTests {
    @Autowired RouteLocator routes;
    @Test void explicitRoutesAreLoaded() {
        var ids = routes.getRoutes().map(r -> r.getId()).collectList()
            .block(java.time.Duration.ofSeconds(10));
        assertTrue(ids != null && ids.containsAll(Set.of("partners", "food", "impact-read")));
    }
}
