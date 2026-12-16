package com.telvora.recharge.payment;

import java.math.BigDecimal;

/**
 * Abstraction over any payment channel: UPI, card, wallet ...
 * RechargeService depends on THIS interface, never on a concrete gateway.
 */
public interface PaymentGateway {

    PaymentResult charge(String msisdn, BigDecimal amount);
}
