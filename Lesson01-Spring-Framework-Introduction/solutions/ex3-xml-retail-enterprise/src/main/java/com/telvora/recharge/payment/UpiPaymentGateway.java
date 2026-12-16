package com.telvora.recharge.payment;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

/** Collects money through UPI (simulated - no real money moves). */
public class UpiPaymentGateway implements PaymentGateway {

    private final AtomicLong sequence = new AtomicLong(700000);

    public UpiPaymentGateway() {
        System.out.println("[init] UpiPaymentGateway created");
    }

    @Override
    public PaymentResult charge(String msisdn, BigDecimal amount) {
        String reference = "UPI-" + sequence.incrementAndGet();
        System.out.println("[UPI] Collected Rs." + amount + " for " + msisdn + " -> " + reference);
        return PaymentResult.approved(reference);
    }
}
