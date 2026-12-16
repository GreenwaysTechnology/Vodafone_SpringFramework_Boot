package com.vadafone.spring.di;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Separate entry point for the dependency injection demo.
 * Component scanning starts from this package (com.vadafone.spring.di),
 * so EmailService and NotificationService are picked up automatically.
 */
@SpringBootApplication
public class DiMainApp {
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(DiMainApp.class, args);

        NotificationService notificationService = context.getBean(NotificationService.class);
        System.out.println(notificationService.notifyCustomer("customer@vodafone.com", "Your bill is ready"));
    }
}
