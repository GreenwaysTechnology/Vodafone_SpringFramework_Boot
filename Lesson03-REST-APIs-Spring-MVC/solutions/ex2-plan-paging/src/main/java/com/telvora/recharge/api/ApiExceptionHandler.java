package com.telvora.recharge.api;

import com.telvora.recharge.exception.PlanAlreadyExistsException;
import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.exception.ResourceNotFoundException;
import com.telvora.recharge.exception.SubscriberNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ONE place that turns every error of every controller into an RFC 9457 problem detail
 * (application/problem+json), so all Telvora APIs fail in the same, documented way.
 *
 * Extending ResponseEntityExceptionHandler gives problem details for Spring MVC's own errors too:
 * missing header, wrong type, unreadable JSON, unsupported method, unknown URL ...
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    static final String PROBLEM_BASE = "https://api.telvora.example/problems/";

    /** 404: unknown plan, recharge or subscriber. */
    @ExceptionHandler({ResourceNotFoundException.class, SubscriberNotFoundException.class})
    public ProblemDetail notFound(RuntimeException e, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "not-found", "Resource not found", e.getMessage(), request);
    }

    /** 409: the plan code is already in the catalogue. */
    @ExceptionHandler(PlanAlreadyExistsException.class)
    public ProblemDetail conflict(PlanAlreadyExistsException e, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "plan-exists", "Plan already exists", e.getMessage(), request);
    }

    /** 422: valid JSON, but a business rule says no (POSTPAID, SUSPENDED, unknown plan, payment declined). */
    @ExceptionHandler(RechargeException.class)
    public ProblemDetail rechargeRejected(RechargeException e, HttpServletRequest request) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "recharge-rejected", "Recharge rejected", e.getMessage(), request);
    }

    /** 400 for @Valid failures: Spring's problem detail, plus one entry per invalid field. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ex.getBody();
        problem.setType(URI.create(PROBLEM_BASE + "invalid-request"));
        problem.setTitle("Invalid request");
        problem.setDetail(ex.getBindingResult().getFieldErrorCount() + " field(s) are invalid");
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField)
                        .thenComparing(fe -> String.valueOf(fe.getDefaultMessage())))
                .map(fe -> {
                    Map<String, String> error = new LinkedHashMap<>();
                    error.put("field", fe.getField());
                    error.put("message", fe.getDefaultMessage());
                    return error;
                })
                .toList();
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    /** Exercise 2: 400 for constraints on @RequestParam / @PathVariable, with one entry per broken parameter. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex, HttpHeaders headers,
                                                                            HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ex.getBody();
        problem.setType(URI.create(PROBLEM_BASE + "invalid-request"));
        problem.setTitle("Invalid request");
        problem.setDetail("One or more request parameters are invalid");
        List<Map<String, String>> errors = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream().map(error -> {
                    Map<String, String> entry = new LinkedHashMap<>();
                    entry.put("parameter", result.getMethodParameter().getParameterName());
                    entry.put("message", error.getDefaultMessage());
                    return entry;
                }))
                .toList();
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    /** Every problem built by Spring's base class passes through here: add the "instance" (the request path). */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(ex, body, headers, statusCode, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem && problem.getInstance() == null
                && request instanceof ServletWebRequest servletRequest) {
            problem.setInstance(URI.create(servletRequest.getRequest().getRequestURI()));
        }
        return response;
    }

    private static ProblemDetail problem(HttpStatus status, String type, String title, String detail,
                                         HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(PROBLEM_BASE + type));
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
