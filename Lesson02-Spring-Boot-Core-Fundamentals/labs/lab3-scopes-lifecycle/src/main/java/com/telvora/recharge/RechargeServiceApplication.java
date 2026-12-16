package com.telvora.recharge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Telvora recharge-service (Lesson 02).
 *
 * @SpringBootApplication is a shortcut for three annotations:
 *   @SpringBootConfiguration  - this class is a @Configuration class
 *   @EnableAutoConfiguration  - let Boot add the beans that the classpath calls for
 *   @ComponentScan            - scan this package (com.telvora.recharge) and its sub-packages
 */
@SpringBootApplication
public class RechargeServiceApplication {

    public static void main(String[] args) {
        // 1. create the ApplicationContext  2. register and create the beans
        // 3. start the embedded web server   4. call the runners
        SpringApplication.run(RechargeServiceApplication.class, args);
    }
}
