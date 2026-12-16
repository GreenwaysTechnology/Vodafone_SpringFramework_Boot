package com.telvora.recharge.api.dto;

import com.telvora.recharge.model.RechargePlan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** JSON body of POST /api/v1/plans. The constraints are checked when the controller says @Valid. */
public record PlanRequest(@NotBlank @Pattern(regexp = "TV-P[PO]-\\d{3,4}", message = "must look like TV-PP-399") String planCode,
                          @NotBlank @Size(max = 40) String name,
                          @NotNull @Positive BigDecimal price,
                          @Positive int validityDays,
                          @PositiveOrZero double dataPerDayGb) {

    public RechargePlan toPlan() {
        return new RechargePlan(planCode, name, price, validityDays, dataPerDayGb);
    }
}
