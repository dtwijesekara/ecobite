package com.ecobite.foodservice.client;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * HTTP clients for the other services. The "http://partner-service" style URLs are logical names:
 * the @LoadBalanced builder resolves them through Eureka, so no host/port is hard-coded.
 */
@Configuration
public class WebConfig {

    /** Prototype: every injection point gets its own builder, so one client's baseUrl can't leak into another. */
    @Bean
    @LoadBalanced
    @Scope("prototype")
    RestClient.Builder loadBalancedRestClientBuilder(
            @Value("${ecobite.clients.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${ecobite.clients.read-timeout-ms:5000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return RestClient.builder().requestFactory(factory);
    }

    @Bean
    RestClient partnerRestClient(@LoadBalanced RestClient.Builder builder,
                                 @Value("${ecobite.clients.partner-service.url:http://partner-service}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }

    @Bean
    RestClient impactRestClient(@LoadBalanced RestClient.Builder builder,
                                @Value("${ecobite.clients.impact-service.url:http://impact-service}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }
}
