package com.telvora.bff.client;

/** recharge-service could not be reached in time (down, or slower than the read timeout). */
public class RechargeServiceUnavailableException extends RuntimeException {

    public RechargeServiceUnavailableException(Throwable cause) {
        super("recharge-service is unavailable: " + cause.getMessage(), cause);
    }
}
