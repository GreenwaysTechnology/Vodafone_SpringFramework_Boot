package com.telvora.recharge.api.dto;

import com.telvora.recharge.model.RechargePlan;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** What the API returns for a plan. Not the domain object: it adds pricePerDay for the apps. */
public record PlanResponse(String planCode,
                           String name,
                           BigDecimal price,
                           int validityDays,
                           double dataPerDayGb,
                           BigDecimal pricePerDay) {

    public static PlanResponse from(RechargePlan plan) {
        BigDecimal perDay = plan.price().divide(BigDecimal.valueOf(plan.validityDays()), 2, RoundingMode.HALF_UP);
        return new PlanResponse(plan.planCode(), plan.name(), plan.price(), plan.validityDays(),
                plan.dataPerDayGb(), perDay);
    }
}
