package com.telvora.recharge.api.dto;

/** JSON body of POST /api/v1/recharges. invoiceEmail is optional (GST invoice). */
public record RechargeRequest(String msisdn,
                              String planCode,
                              String invoiceEmail) {
}
