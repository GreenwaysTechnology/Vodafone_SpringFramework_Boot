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

// Runs once for every HTTP request, before it reaches a controller,
// and logs the request method and URI. Execution time is logged by RequestTimerFilter.
// @Order(1): runs first, before RequestTimerFilter (@Order(2)).
@Component
@Order(1)
public class RequestLoggingFilter extends OncePerRequestFilter {


    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String method = request.getMethod();                 // GET, POST, PATCH, DELETE ...
        String uri = request.getRequestURI();                // e.g. /api/products/1
        String query = request.getQueryString();             // e.g. name=iphone (null if none)
        String fullUri = (query == null) ? uri : uri + "?" + query;

        log.info("Request  -> {} {}", method, fullUri);

        // pass the request on to the next filter (RequestTimerFilter) / controller
        filterChain.doFilter(request, response);

        log.info("Response <- {} {} : status {}", method, fullUri, response.getStatus());
    }
}
