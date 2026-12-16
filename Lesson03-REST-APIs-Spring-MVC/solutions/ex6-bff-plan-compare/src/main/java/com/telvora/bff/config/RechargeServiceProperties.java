package com.telvora.bff.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;

/** Where recharge-service lives: telvora.bff.recharge-service.base-url. */
@ConfigurationProperties(prefix = "telvora.bff.recharge-service")
public record RechargeServiceProperties(URI baseUrl) {
}
