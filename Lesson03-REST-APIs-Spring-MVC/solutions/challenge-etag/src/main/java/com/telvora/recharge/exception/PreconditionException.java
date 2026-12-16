package com.telvora.recharge.exception;

import org.springframework.http.HttpStatus;

/** Challenge: a conditional request failed: 428 (If-Match missing) or 412 (If-Match is stale). */
public class PreconditionException extends RuntimeException {

    private final HttpStatus status;

    public PreconditionException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
