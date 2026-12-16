package com.telvora.bff.client.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Only the fields the app shows. recharge-service sends more (paymentReference, invoiceEmail ...):
 * unknown JSON properties are ignored, so the upstream can grow without breaking the BFF ("tolerant reader").
 */
public record RechargeDto(long id, String transactionId, String msisdn, String planCode, BigDecimal amount,
                          LocalDate validTill, String channel, Instant createdAt) {
}
