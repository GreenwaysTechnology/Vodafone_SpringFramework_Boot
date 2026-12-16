package com.telvora.bff.client.dto;

/** Body sent to POST /api/v1/recharges of recharge-service. */
public record RechargeCommand(String msisdn, String planCode, String invoiceEmail) {
}
