package com.telvora.recharge.repository;

import com.telvora.recharge.model.RechargePlan;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Plan catalogue with the canonical Telvora prepaid plans. */
@Repository
public class InMemoryPlanRepository implements PlanRepository {

    private final Map<String, RechargePlan> plans = new LinkedHashMap<>();

    public InMemoryPlanRepository() {
        System.out.println("[init] InMemoryPlanRepository created");   // keep constructors cheap
    }

    /** Initialisation work belongs here: it runs once the bean is fully constructed and injected. */
    @PostConstruct
    public void loadCatalogue() {
        add(new RechargePlan("TV-PP-199", "Smart 199", new BigDecimal("199.00"), 28, 1.0));
        add(new RechargePlan("TV-PP-299", "Unlimited 299", new BigDecimal("299.00"), 28, 1.5));
        add(new RechargePlan("TV-PP-479", "Value 479", new BigDecimal("479.00"), 56, 1.5));
        add(new RechargePlan("TV-PP-719", "Super 719", new BigDecimal("719.00"), 84, 2.0));
        add(new RechargePlan("TV-PP-2999", "Annual 2999", new BigDecimal("2999.00"), 365, 2.5));
        System.out.println("[lifecycle] @PostConstruct InMemoryPlanRepository: catalogue loaded with "
                + plans.size() + " plans");
    }

    private void add(RechargePlan plan) {
        plans.put(plan.planCode(), plan);
    }

    @Override
    public Optional<RechargePlan> findByCode(String planCode) {
        return Optional.ofNullable(plans.get(planCode));
    }

    @Override
    public List<RechargePlan> findAll() {
        return new ArrayList<>(plans.values());
    }
}
