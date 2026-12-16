package com.telvora.recharge.service;

import com.telvora.recharge.model.RechargePlan;
import com.telvora.recharge.repository.PlanRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Catalogue rules for the plan API. The controller deals with HTTP; this class deals with plans.
 * (recharge-service owns the catalogue until catalog-service exists.)
 */
@Service
public class PlanCatalogService {

    private final PlanRepository planRepository;

    public PlanCatalogService(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    /** All plans, cheapest first, optionally filtered by maximum price and minimum data per day. */
    public List<RechargePlan> search(BigDecimal maxPrice, double minDataPerDayGb) {
        return planRepository.findAll().stream()
                .filter(plan -> maxPrice == null || plan.price().compareTo(maxPrice) <= 0)
                .filter(plan -> plan.dataPerDayGb() >= minDataPerDayGb)
                .sorted(Comparator.comparing(RechargePlan::price).thenComparing(RechargePlan::planCode))
                .toList();
    }

    public Optional<RechargePlan> find(String planCode) {
        return planRepository.findByCode(planCode);
    }

    /** @return false if a plan with this code already exists (nothing is changed) */
    public boolean create(RechargePlan plan) {
        if (planRepository.findByCode(plan.planCode()).isPresent()) {
            return false;
        }
        planRepository.save(plan);
        return true;
    }

    /** Replaces name, price, validity and data of an existing plan; the code never changes. */
    public Optional<RechargePlan> update(RechargePlan plan) {
        if (planRepository.findByCode(plan.planCode()).isEmpty()) {
            return Optional.empty();
        }
        planRepository.save(plan);
        return Optional.of(plan);
    }

    public boolean delete(String planCode) {
        return planRepository.deleteByCode(planCode);
    }
}
