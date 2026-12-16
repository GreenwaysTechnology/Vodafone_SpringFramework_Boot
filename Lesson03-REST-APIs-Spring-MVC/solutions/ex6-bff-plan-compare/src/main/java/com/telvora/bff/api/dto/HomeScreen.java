package com.telvora.bff.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Exactly what the MyTelvora home screen shows, in one JSON object. */
public record HomeScreen(String greeting,
                         String msisdn,
                         String status,
                         CurrentPlan currentPlan,
                         LastRecharge lastRecharge,
                         List<SuggestedPlan> suggestedPlans) {

    public record CurrentPlan(String planCode, String name, LocalDate validTill, long daysLeft, boolean expiringSoon) {
    }

    public record LastRecharge(String transactionId, String planCode, BigDecimal amount, LocalDate rechargedOn) {
    }

    public record SuggestedPlan(String planCode, String name, BigDecimal price, double dataPerDayGb, BigDecimal pricePerDay) {
    }
}
