package com.telvora.recharge.batch;

import com.telvora.recharge.model.RechargePlan;
import com.telvora.recharge.repository.PlanRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Catalogue report for the pricing team: what does each plan cost per day, and how much data does it give?
 * Run with: --spring.profiles.active=batch --job=plan-report
 */
@Component
public class PlanReportJob {

    private final PlanRepository planRepository;

    public PlanReportJob(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    /** Prints the report and returns the number of plans in it. */
    public int print() {
        List<RechargePlan> plans = planRepository.findAll();
        System.out.println(String.format("%-11s %-14s %9s %6s %8s %10s %9s",
                "Plan", "Name", "Price", "Days", "GB/day", "Rs./day", "Total GB"));
        for (RechargePlan plan : plans) {
            BigDecimal perDay = plan.price().divide(BigDecimal.valueOf(plan.validityDays()), 2, RoundingMode.HALF_UP);
            double totalData = plan.dataPerDayGb() * plan.validityDays();
            System.out.println(String.format("%-11s %-14s %9s %6d %8.1f %10s %9.1f",
                    plan.planCode(), plan.name(), plan.price(), plan.validityDays(), plan.dataPerDayGb(), perDay, totalData));
        }
        return plans.size();
    }
}
