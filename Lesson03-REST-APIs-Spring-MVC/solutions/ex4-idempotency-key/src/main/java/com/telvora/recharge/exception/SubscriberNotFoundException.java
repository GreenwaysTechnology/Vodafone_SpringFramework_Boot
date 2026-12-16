package com.telvora.recharge.exception;

/**
 * Business rule 1 failed: the MSISDN is not a Telvora subscriber.
 * Still a RechargeException (callers that catch RechargeException keep working),
 * but the API answers 404 instead of 422.
 */
public class SubscriberNotFoundException extends RechargeException {

    public SubscriberNotFoundException(String msisdn) {
        super("Subscriber " + msisdn + " not found");
    }
}
