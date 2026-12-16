package com.telvora.recharge.api.dto;

import com.telvora.recharge.model.RechargePlan;

import java.math.BigDecimal;

/** JSON body of PUT /api/v1/plans/{planCode}: everything except the code, which comes from the URL. */
public record PlanUpdateRequest(String name,
                                BigDecimal price,
                                int validityDays,
                                double dataPerDayGb) {

    public RechargePlan toPlan(String planCode) {
        return new RechargePlan(planCode, name, price, validityDays, dataPerDayGb);
    }
}
