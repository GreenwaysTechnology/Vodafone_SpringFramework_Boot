package com.telvora.recharge.api.dto;

import com.telvora.recharge.model.Channel;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.model.RechargeTransaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** A stored recharge as the API shows it: a flat JSON object. */
public record RechargeResponse(long id,
                               String transactionId,
                               String msisdn,
                               String planCode,
                               BigDecimal amount,
                               LocalDate validTill,
                               String paymentReference,
                               Channel channel,
                               String invoiceEmail,
                               Instant createdAt) {

    public static RechargeResponse from(RechargeTransaction t) {
        RechargeReceipt r = t.receipt();
        return new RechargeResponse(t.id(), r.transactionId(), r.msisdn(), r.planCode(), r.amount(),
                r.validTill(), r.paymentReference(), t.channel(), t.invoiceEmail(), t.createdAt());
    }
}
