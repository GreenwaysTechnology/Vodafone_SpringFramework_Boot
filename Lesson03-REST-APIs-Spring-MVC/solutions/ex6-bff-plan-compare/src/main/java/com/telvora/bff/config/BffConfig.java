package com.telvora.bff.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class BffConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Kolkata"));
    }

    /**
     * One RestClient for recharge-service. Built from Boot's RestClient.Builder, so it already has
     * the JSON converters, the timeouts from spring.http.clients.* and observability.
     * Every call from the app is marked with X-Channel: APP.
     */
    @Bean
    public RestClient rechargeServiceRestClient(RestClient.Builder builder, RechargeServiceProperties properties) {
        return builder
                .baseUrl(properties.baseUrl().toString())
                .defaultHeader("X-Channel", "APP")
                .build();
    }
}
