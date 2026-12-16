package com.telvora.recharge.api.dto;

import com.telvora.recharge.model.RechargePlan;

import java.math.BigDecimal;

/** JSON body of POST /api/v1/plans. A record: immutable, with equals/hashCode/toString for free. */
public record PlanRequest(String planCode,
                          String name,
                          BigDecimal price,
                          int validityDays,
                          double dataPerDayGb) {

    public RechargePlan toPlan() {
        return new RechargePlan(planCode, name, price, validityDays, dataPerDayGb);
    }
}
