package com.vadafone.spring.conditional;

import org.springframework.stereotype.Service;

// Registered as a bean by component scanning
@Service
public class Engine {

    public Engine() {
        System.out.println("Engine bean created");
    }

    public String start() {
        return "Engine started";
    }
}
