package com.telvora.recharge.exception;

/** A plan, recharge or subscriber that the client asked for does not exist: HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
