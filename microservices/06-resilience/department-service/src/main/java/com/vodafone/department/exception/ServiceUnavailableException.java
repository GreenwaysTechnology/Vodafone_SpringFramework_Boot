package com.vodafone.department.exception;

/** Another service that we need did not answer. */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String service, Throwable cause) {
        super(service + " did not answer. Please try again later.", cause);
    }
}
