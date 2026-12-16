package com.telvora.bff.api.dto;

import java.math.BigDecimal;
import java.util.List;

/** Exercise 6: the "compare plans" screen of the MyTelvora app. */
public record PlanComparison(List<ComparedPlan> plans, String bestValuePlanCode) {

    public record ComparedPlan(String planCode, String name, BigDecimal price, int validityDays,
                               BigDecimal pricePerDay, double totalDataGb, BigDecimal pricePerGb) {
    }
}
