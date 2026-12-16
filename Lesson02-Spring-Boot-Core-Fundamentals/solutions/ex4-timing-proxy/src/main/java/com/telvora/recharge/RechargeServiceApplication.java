package com.telvora.recharge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Profiles;

/**
 * Telvora recharge-service (Lesson 02).
 *
 * @SpringBootApplication is a shortcut for three annotations:
 *   @SpringBootConfiguration  - this class is a @Configuration class
 *   @EnableAutoConfiguration  - let Boot add the beans that the classpath calls for
 *   @ComponentScan            - scan this package (com.telvora.recharge) and its sub-packages
 *
 * @ConfigurationPropertiesScan finds @ConfigurationProperties classes such as RechargeProperties.
 *
 * One jar, two ways to run:
 *   web service (default)  java -jar recharge-service-2.0.0.jar
 *   batch job              java -jar recharge-service-2.0.0.jar --spring.profiles.active=batch --job=...
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class RechargeServiceApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(RechargeServiceApplication.class, args);

        if (context.getEnvironment().acceptsProfiles(Profiles.of("batch"))) {
            // A batch run must END: close the context (so @PreDestroy runs)
            // and hand the job's exit code (ExitCodeGenerator) to the operating system.
            System.exit(SpringApplication.exit(context));
        }
    }
}
