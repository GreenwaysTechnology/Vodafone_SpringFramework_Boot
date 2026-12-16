package com.telvora.recharge.exception;

/** POST of a plan code that is already in the catalogue: HTTP 409. */
public class PlanAlreadyExistsException extends RuntimeException {

    public PlanAlreadyExistsException(String planCode) {
        super("Plan " + planCode + " already exists");
    }
}
