package com.telvora.recharge.repository;

import com.telvora.recharge.model.RechargePlan;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Plan catalogue with the canonical Telvora prepaid plans.
 * Writable through the catalogue API, so it must be safe for concurrent HTTP threads:
 * a ConcurrentHashMap instead of the LinkedHashMap of Lab 1 (findAll sorts, because a
 * ConcurrentHashMap has no order).
 */
@Repository
public class InMemoryPlanRepository implements PlanRepository {

    private final ConcurrentMap<String, RechargePlan> plans = new ConcurrentHashMap<>();

    public InMemoryPlanRepository() {
        System.out.println("[init] InMemoryPlanRepository created");
    }

    /** Seed data: the catalogue is loaded once the bean is fully constructed. */
    @PostConstruct
    public void loadCatalogue() {
        save(new RechargePlan("TV-PP-199", "Smart 199", new BigDecimal("199.00"), 28, 1.0));
        save(new RechargePlan("TV-PP-299", "Unlimited 299", new BigDecimal("299.00"), 28, 1.5));
        save(new RechargePlan("TV-PP-479", "Value 479", new BigDecimal("479.00"), 56, 1.5));
        save(new RechargePlan("TV-PP-719", "Super 719", new BigDecimal("719.00"), 84, 2.0));
        save(new RechargePlan("TV-PP-2999", "Annual 2999", new BigDecimal("2999.00"), 365, 2.5));
        System.out.println("[lifecycle] @PostConstruct InMemoryPlanRepository: catalogue loaded with "
                + plans.size() + " plans");
    }

    @Override
    public Optional<RechargePlan> findByCode(String planCode) {
        return Optional.ofNullable(plans.get(planCode));
    }

    @Override
    public List<RechargePlan> findAll() {
        return plans.values().stream()
                .sorted(Comparator.comparing(RechargePlan::price).thenComparing(RechargePlan::planCode))
                .toList();
    }

    @Override
    public void save(RechargePlan plan) {
        plans.put(plan.planCode(), plan);
    }

    @Override
    public boolean deleteByCode(String planCode) {
        return plans.remove(planCode) != null;
    }
}
