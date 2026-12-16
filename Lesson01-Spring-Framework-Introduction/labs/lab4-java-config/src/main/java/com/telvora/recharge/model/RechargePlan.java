package com.telvora.recharge.model;

import java.math.BigDecimal;

/** A prepaid recharge plan from the Telvora product catalogue. */
public record RechargePlan(String planCode,
                           String name,
                           BigDecimal price,
                           int validityDays,
                           double dataPerDayGb) {
}
