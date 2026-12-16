package com.telvora.recharge.api.dto;

import com.telvora.recharge.model.RechargePlan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** JSON body of PUT /api/v1/plans/{planCode}: everything except the code, which comes from the URL. */
public record PlanUpdateRequest(@NotBlank @Size(max = 40) String name,
                                @NotNull @Positive BigDecimal price,
                                @Positive int validityDays,
                                @PositiveOrZero double dataPerDayGb) {

    public RechargePlan toPlan(String planCode) {
        return new RechargePlan(planCode, name, price, validityDays, dataPerDayGb);
    }
}
