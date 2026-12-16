package com.telvora.bff.client.dto;

import java.math.BigDecimal;

public record PlanDto(String planCode, String name, BigDecimal price, int validityDays,
                      double dataPerDayGb, BigDecimal pricePerDay) {
}
