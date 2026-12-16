package com.telvora.recharge.exception;

/** Velocity rule: too many recharges for one number today: HTTP 429. */
public class TooManyRechargesException extends RuntimeException {

    private final long retryAfterSeconds;

    public TooManyRechargesException(String msisdn, int maxPerDay, long retryAfterSeconds) {
        super("Daily limit reached: " + msisdn + " can be recharged at most " + maxPerDay + " times a day");
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
