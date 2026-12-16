package com.telvora.recharge.exception;

/** The Idempotency-Key is being used for a different request, or the first request is still running: HTTP 409. */
public class IdempotencyConflictException extends RuntimeException {

    public IdempotencyConflictException(String message) {
        super(message);
    }
}
