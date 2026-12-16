package com.telvora.bff.api;

import com.telvora.bff.client.RechargeServiceUnavailableException;
import com.telvora.bff.client.UpstreamProblemException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;

/** The app always gets a problem detail: passed through from recharge-service, or 503 when it is down. */
@RestControllerAdvice
public class BffExceptionHandler extends ResponseEntityExceptionHandler {

    /** recharge-service said 404 / 422 ...: keep its status and message, point at the BFF path. */
    @ExceptionHandler(UpstreamProblemException.class)
    public ProblemDetail upstreamProblem(UpstreamProblemException e, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(e.getStatus(), e.getMessage());
        if (e.getProblem() != null) {
            problem.setTitle(e.getProblem().getTitle());
            problem.setType(e.getProblem().getType());
        }
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("upstream", "recharge-service");
        return problem;
    }

    /** recharge-service did not answer: 503 and a hint when to retry. */
    @ExceptionHandler(RechargeServiceUnavailableException.class)
    public ResponseEntity<ProblemDetail> unavailable(RechargeServiceUnavailableException e, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Recharges are temporarily unavailable. Please try again in a minute.");
        problem.setTitle("Service unavailable");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("upstream", "recharge-service");
        System.out.println("[bff] " + e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).header("Retry-After", "60").body(problem);
    }
}
