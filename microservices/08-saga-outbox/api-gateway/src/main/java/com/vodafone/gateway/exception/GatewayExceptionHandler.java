package com.vodafone.gateway.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

/** No healthy instance, connection refused or too slow: reported as 503, not as an error of the gateway. */
@RestControllerAdvice
public class GatewayExceptionHandler {

    @ExceptionHandler(RestClientException.class)
    public ProblemDetail serviceUnreachable(RestClientException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "The service did not answer. Please try again later.");
    }
}
