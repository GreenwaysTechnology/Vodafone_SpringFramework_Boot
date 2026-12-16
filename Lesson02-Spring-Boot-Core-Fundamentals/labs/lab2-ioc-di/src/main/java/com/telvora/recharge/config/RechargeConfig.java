package com.telvora.recharge.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Java configuration for beans we cannot annotate ourselves.
 * java.time.Clock is a JDK class: we cannot put @Component on it, so we declare it with @Bean.
 */
@Configuration
public class RechargeConfig {

    /** Telvora operates in India: every "today" in recharge-service is an Asia/Kolkata date. */
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Kolkata"));
    }
}
