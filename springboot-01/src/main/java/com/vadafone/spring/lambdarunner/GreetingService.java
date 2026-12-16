package com.vadafone.spring.lambdarunner;

import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    public String greet() {
        return "Hello from GreetingService!";
    }

    // Has the same shape as CommandLineRunner.run(String... args),
    // so it can be used as a method reference
    public void printArgs(String... args) {
        System.out.println("[Order 3 - Method reference runner] args = " + String.join(", ", args));
    }
}
