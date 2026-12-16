package com.vadafone.spring.value;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class ValueMainApp {
    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(ValueMainApp.class, args);

        UserDb userDb = context.getBean(UserDb.class);
        userDb.printDetails();
    }
}
