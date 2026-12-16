package com.telvora.recharge.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Type-safe view of everything under "telvora.recharge" in application.yml.
 * Exercise 5: @Validated makes Boot check the values at startup. A bad value stops
 * the application immediately with a clear message, instead of failing on the first recharge.
 */
@ConfigurationProperties(prefix = "telvora.recharge")
@Validated
public record RechargeProperties(@DefaultValue("RCH") @Pattern(regexp = "[A-Z]{3}") String transactionPrefix,
                                 @DefaultValue @Valid Offer offer) {

    /** A festival offer: bonus data on selected plans, switched on or off per environment. */
    public record Offer(boolean enabled,
                        @NotBlank String name,
                        @Min(0) @Max(10) int bonusDataGb,
                        @DefaultValue List<String> eligiblePlans) {

        public boolean appliesTo(String planCode) {
            return enabled && eligiblePlans.contains(planCode);
        }
    }
}
