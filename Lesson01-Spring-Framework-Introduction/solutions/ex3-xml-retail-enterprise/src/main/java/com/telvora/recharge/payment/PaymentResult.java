package com.telvora.recharge.payment;

/** Outcome of a payment attempt with a payment provider. */
public record PaymentResult(boolean success, String reference, String message) {

    public static PaymentResult approved(String reference) {
        return new PaymentResult(true, reference, "Payment successful");
    }

    public static PaymentResult declined(String reason) {
        return new PaymentResult(false, null, reason);
    }
}
