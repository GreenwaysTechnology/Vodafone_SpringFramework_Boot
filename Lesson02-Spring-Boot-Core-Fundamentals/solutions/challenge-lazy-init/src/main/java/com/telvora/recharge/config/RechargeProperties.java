package com.telvora.recharge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;

/**
 * Type-safe view of everything under "telvora.recharge" in application.yml.
 * Boot binds the YAML tree to this record at startup (relaxed binding:
 * transaction-prefix, transactionPrefix and TELVORA_RECHARGE_TRANSACTIONPREFIX all work).
 */
@ConfigurationProperties(prefix = "telvora.recharge")
public record RechargeProperties(@DefaultValue("RCH") String transactionPrefix,
                                 @DefaultValue Offer offer) {

    /** A festival offer: bonus data on selected plans, switched on or off per environment. */
    public record Offer(boolean enabled,
                        String name,
                        int bonusDataGb,
                        @DefaultValue List<String> eligiblePlans) {

        public boolean appliesTo(String planCode) {
            return enabled && eligiblePlans.contains(planCode);
        }
    }
}
