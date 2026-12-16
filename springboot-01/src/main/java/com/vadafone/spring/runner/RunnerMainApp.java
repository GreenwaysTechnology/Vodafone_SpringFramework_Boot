package com.vadafone.spring.runner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RunnerMainApp {
    public static void main(String[] args) {
        System.out.println("Before SpringApplication.run()");
        SpringApplication.run(RunnerMainApp.class, args);
        // No getBean() needed: StartupRunner runs on its own during startup
        System.out.println("After SpringApplication.run()");
    }
}
