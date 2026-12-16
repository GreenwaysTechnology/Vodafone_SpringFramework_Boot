package com.telvora.recharge.exception;

/** Raised when a recharge violates a business rule. */
public class RechargeException extends RuntimeException {

    public RechargeException(String message) {
        super(message);
    }
}
