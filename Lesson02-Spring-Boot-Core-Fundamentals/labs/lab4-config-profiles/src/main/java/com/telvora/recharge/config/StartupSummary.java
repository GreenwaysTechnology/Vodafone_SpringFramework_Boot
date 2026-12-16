package com.telvora.recharge.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * One line in the log that tells operations what this instance is running with.
 * It shows the forms of @Value side by side; RechargeProperties shows the type-safe alternative.
 */
@Component
public class StartupSummary {

    private final String appName;
    private final int port;
    private final String profiles;
    private final int planCount;
    private final int capacityTarget;
    private final RechargeProperties recharge;

    public StartupSummary(
            @Value("${spring.application.name}") String appName,             // ${...} property placeholder
            @Value("${server.port:8080}") int port,                           // placeholder with a default
            @Value("#{environment.getActiveProfiles().length == 0 ? 'default' : "
                    + "T(String).join(',', environment.getActiveProfiles())}") String profiles,   // SpEL: ternary + static call
            @Value("#{inMemoryPlanRepository.findAll().size()}") int planCount,              // SpEL: call another bean
            @Value("#{${telvora.capacity.peak-recharges-per-second:3000} * 1.2}") int capacityTarget, // SpEL: arithmetic
            RechargeProperties recharge) {                                    // the type-safe way
        this.appName = appName;
        this.port = port;
        this.profiles = profiles;
        this.planCount = planCount;
        this.capacityTarget = capacityTarget;
        this.recharge = recharge;
    }

    @PostConstruct
    public void print() {
        RechargeProperties.Offer offer = recharge.offer();
        System.out.println("[startup] " + appName + " | profiles: " + profiles + " | port: " + port
                + " | plans: " + planCount + " | capacity target: " + capacityTarget + " recharges/s"
                + " | offer: " + offer.name() + (offer.enabled() ? " ON " + offer.eligiblePlans() : " OFF"));
    }
}
