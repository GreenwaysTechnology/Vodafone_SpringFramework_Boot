package com.vodafone.exception;

/** Thrown when a customer or order with the given id does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    private final String resource;

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found with id: " + id);
        this.resource = resource;
    }

    public ResourceNotFoundException(String resource, String message) {
        super(message);
        this.resource = resource;
    }

    public String getResource() {
        return resource;
    }
}
