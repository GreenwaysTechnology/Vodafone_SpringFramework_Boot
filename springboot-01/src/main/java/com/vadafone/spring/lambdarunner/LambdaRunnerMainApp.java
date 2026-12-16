package com.vadafone.spring.lambdarunner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

/**
 * CommandLineRunner has a single abstract method: run(String... args).
 * That makes it a functional interface, so instead of writing a separate class
 * we can return a lambda (or method reference) from a @Bean method.
 *
 * @Order controls the sequence: the LOWER the number, the EARLIER the runner runs.
 */
@SpringBootApplication
public class LambdaRunnerMainApp {

    public static void main(String[] args) {
        System.out.println("Before SpringApplication.run()");
        SpringApplication.run(LambdaRunnerMainApp.class, args);
        System.out.println("After SpringApplication.run()");
    }

    // 1. Lambda style: the lambda body IS the run() method
    @Bean
    @Order(1)
    public CommandLineRunner lambdaRunner() {
        return args -> System.out.println("[Order 1 - Lambda runner] Application started with " + args.length + " argument(s)");
    }

    // 2. Lambda with a dependency: Spring injects GreetingService as the @Bean method parameter
    @Bean
    @Order(2)
    public CommandLineRunner serviceRunner(GreetingService greetingService) {
        return args -> {
            System.out.println("[Order 2 - Lambda runner with service] " + greetingService.greet());
            for (String arg : args) {
                System.out.println("[Order 2 - Lambda runner with service] Argument: " + arg);
            }
        };
    }

    // 3. Method reference style: printArgs(String...) matches run(String...)
    @Bean
    @Order(3)
    public CommandLineRunner methodReferenceRunner(GreetingService greetingService) {
        return greetingService::printArgs;
    }
}
