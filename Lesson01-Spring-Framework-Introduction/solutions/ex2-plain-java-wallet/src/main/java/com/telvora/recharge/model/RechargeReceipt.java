package com.telvora.recharge.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** What the customer gets back after a successful recharge. */
public record RechargeReceipt(String transactionId,
                              String msisdn,
                              String planCode,
                              BigDecimal amount,
                              LocalDate validTill,
                              String paymentReference) {

    public String summary() {
        return """
                Recharge successful!
                  Txn ID      : %s
                  Mobile      : %s
                  Plan        : %s (Rs.%s)
                  Valid till  : %s
                  Payment ref : %s""".formatted(transactionId, msisdn, planCode, amount,
                validTill, paymentReference);
    }
}
