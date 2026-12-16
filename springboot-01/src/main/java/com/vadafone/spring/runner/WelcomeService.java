package com.vadafone.spring.runner;

import org.springframework.stereotype.Service;

@Service
public class WelcomeService {

    public String welcome() {
        return "Welcome to Vodafone Spring Boot training!";
    }
}
