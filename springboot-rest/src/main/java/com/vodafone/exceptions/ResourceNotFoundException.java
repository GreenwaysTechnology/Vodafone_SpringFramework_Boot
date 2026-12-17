package com.vodafone.exceptions;

// Thrown from endpoints when a requested resource does not exist.
// The message passed in is returned to the client by GlobalExceptionHandler.
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
