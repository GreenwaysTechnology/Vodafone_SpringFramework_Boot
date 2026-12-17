package com.vodafone.interceptors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

// Interceptor: runs inside Spring MVC, after the filters and around the controller method.
// Registered in WebConfig.
@Component
public class SimpleInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(SimpleInterceptor.class);

    // Before the controller method runs. Return true to continue, false to stop the request here.
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        log.info("Interceptor: preHandle - before the controller method");
        return true;
    }

    // After the controller method returns normally (not called if it throws an exception).
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) {
        log.info("Interceptor: postHandle - after the controller method");
    }

    // After the request is complete - always called, even if an exception was thrown.
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        log.info("Interceptor: afterCompletion - request completed");
    }
}
