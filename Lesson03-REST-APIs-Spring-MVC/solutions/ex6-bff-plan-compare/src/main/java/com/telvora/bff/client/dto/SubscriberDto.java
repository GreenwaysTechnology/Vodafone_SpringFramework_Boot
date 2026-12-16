package com.telvora.bff.client.dto;

import java.time.LocalDate;

/** recharge-service's subscriber JSON, as far as the BFF needs it. */
public record SubscriberDto(String msisdn, String name, String connectionType, String status,
                            String currentPlanCode, LocalDate validTill) {
}
