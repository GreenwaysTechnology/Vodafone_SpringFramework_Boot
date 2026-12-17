package com.vodafone.exception;

/** Thrown when a unique value (such as a student's email or a course code) is already taken. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
