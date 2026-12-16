package com.telvora.recharge.payment;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

/** Charges a saved (tokenised) debit/credit card (simulated). */
@Component
@ConditionalOnProperty(name = "telvora.payment.gateway", havingValue = "card")
public class CardPaymentGateway implements PaymentGateway {

    private final AtomicLong sequence = new AtomicLong(800000);

    public CardPaymentGateway() {
        System.out.println("[init] CardPaymentGateway created");
    }

    @Override
    public PaymentResult charge(String msisdn, BigDecimal amount) {
        String reference = "CARD-" + sequence.incrementAndGet();
        System.out.println("[CARD] Charged Rs." + amount + " to saved card for " + msisdn + " -> " + reference);
        return PaymentResult.approved(reference);
    }
}
