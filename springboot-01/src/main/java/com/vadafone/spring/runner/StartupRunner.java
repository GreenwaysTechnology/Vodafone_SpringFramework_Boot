package com.vadafone.spring.runner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Separate class implementing CommandLineRunner.
 * Spring Boot calls run(...) automatically, once, after the application context
 * is fully started, so all beans (like WelcomeService) are ready to use here.
 */
@Component
public class StartupRunner implements CommandLineRunner {

    @Autowired
    private WelcomeService welcomeService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("StartupRunner.run() called by Spring Boot");
        System.out.println(welcomeService.welcome());

        // args are the command-line arguments passed to the application
        System.out.println("Number of arguments: " + args.length);
        for (String arg : args) {
            System.out.println("Argument: " + arg);
        }
    }
}
