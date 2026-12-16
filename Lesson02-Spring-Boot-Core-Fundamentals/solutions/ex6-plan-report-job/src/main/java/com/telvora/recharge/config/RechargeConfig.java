package com.telvora.recharge.config;

import org.springframework.beans.factory.annotation.Value;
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

    /** The zone now comes from configuration (telvora.time-zone); Spring converts the String to a ZoneId. */
    @Bean
    public Clock clock(@Value("${telvora.time-zone:Asia/Kolkata}") ZoneId zone) {
        return Clock.system(zone);
    }
}
