package com.telvora.bff.client;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

/** recharge-service answered with a 4xx problem detail; the BFF passes it on to the app. */
public class UpstreamProblemException extends RuntimeException {

    private final HttpStatusCode status;
    private final ProblemDetail problem;

    public UpstreamProblemException(HttpStatusCode status, ProblemDetail problem) {
        super(problem != null ? problem.getDetail() : "recharge-service returned " + status);
        this.status = status;
        this.problem = problem;
    }

    public HttpStatusCode getStatus() {
        return status;
    }

    public ProblemDetail getProblem() {
        return problem;
    }
}
