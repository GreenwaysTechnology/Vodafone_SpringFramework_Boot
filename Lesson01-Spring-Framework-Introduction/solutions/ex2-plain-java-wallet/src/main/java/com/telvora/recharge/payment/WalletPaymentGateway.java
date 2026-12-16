package com.telvora.recharge.payment;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

/** Debits the Telvora Wallet balance of the customer (simulated). */
public class WalletPaymentGateway implements PaymentGateway {

    private final AtomicLong sequence = new AtomicLong(900000);

    public WalletPaymentGateway() {
        System.out.println("[init] WalletPaymentGateway created");
    }

    @Override
    public PaymentResult charge(String msisdn, BigDecimal amount) {
        String reference = "WALLET-" + sequence.incrementAndGet();
        System.out.println("[WALLET] Debited Rs." + amount + " from Telvora Wallet of " + msisdn + " -> " + reference);
        return PaymentResult.approved(reference);
    }
}
