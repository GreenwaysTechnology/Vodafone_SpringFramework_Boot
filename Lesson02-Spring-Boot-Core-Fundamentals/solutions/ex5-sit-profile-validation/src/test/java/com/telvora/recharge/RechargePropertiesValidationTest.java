package com.telvora.recharge;

import com.telvora.recharge.config.RechargeProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/** Starts a tiny context with ONLY RechargeProperties: fast, and focused on binding + validation. */
class RechargePropertiesValidationTest {

    @Configuration
    @EnableConfigurationProperties(RechargeProperties.class)
    static class PropertiesOnly {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(PropertiesOnly.class)
            .withPropertyValues("telvora.recharge.offer.name=Diwali Dhamaka");

    @Test
    void validValuesBind() {
        runner.withPropertyValues("telvora.recharge.transaction-prefix=SIT")
                .run(context -> assertThat(context.getBean(RechargeProperties.class).transactionPrefix()).isEqualTo("SIT"));
    }

    @Test
    void lowerCasePrefixStopsTheStartup() {
        runner.withPropertyValues("telvora.recharge.transaction-prefix=rch")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().hasMessageContaining("transactionPrefix"));
    }

    @Test
    void tooMuchBonusDataStopsTheStartup() {
        runner.withPropertyValues("telvora.recharge.offer.bonus-data-gb=50")
                .run(context -> assertThat(context).hasFailed());
    }
}
