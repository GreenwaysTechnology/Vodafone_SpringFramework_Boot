package com.vodafone.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Runs once for every HTTP request and logs how long the request took to process.
// @Order(2): runs after RequestLoggingFilter (@Order(1)), so it times only the controller work.
@Component
@Order(2)
public class RequestTimerFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestTimerFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        long startTime = System.currentTimeMillis();         // time before the controller runs
        try {
            // pass the request on to the next filter / controller
            filterChain.doFilter(request, response);
        } finally {
            // finally: the time is logged even if the request fails with an exception
            long executionTime = System.currentTimeMillis() - startTime;
            log.info("Timer    : {} {} : execution time {} ms",
                    request.getMethod(), request.getRequestURI(), executionTime);
        }
    }
}
