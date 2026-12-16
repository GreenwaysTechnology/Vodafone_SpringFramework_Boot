package com.telvora.recharge.payment;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

/** Collects money through UPI (simulated - no real money moves). */
@Component
@Primary   // default gateway when several PaymentGateway beans exist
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
