package com.vadafone.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.util.Arrays;

@SpringBootApplication
public class MainApp {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(MainApp.class, args);

        UserService userDb = context.getBean(UserService.class);

        System.out.println("Name  : " + userDb.getName());
        System.out.println("Email : " + userDb.getEmail());
        System.out.println("City  : " + userDb.getCity());
        System.out.println("State : " + userDb.getState());
        System.out.println(userDb);

        UserEnvironment userEnv = context.getBean(UserEnvironment.class);
        userEnv.printUserDetails();

        UserProperties userProps = context.getBean(UserProperties.class);

        System.out.println("---- Properties read using @ConfigurationProperties ----");
        System.out.println("Name    : " + userProps.getName());
        System.out.println("Email   : " + userProps.getEmail());
        System.out.println("City    : " + userProps.getCity());
        System.out.println("State   : " + userProps.getState());
        System.out.println("Age     : " + userProps.getAge());
        System.out.println("Skills  : " + userProps.getSkills());
        System.out.println("Street  : " + userProps.getAddress().getStreet());
        System.out.println("Pincode : " + userProps.getAddress().getPincode());
        System.out.println(userProps);

        System.out.println("---- Profiles ----");
        Environment env = context.getEnvironment();
        System.out.println("Active profiles : " + Arrays.toString(env.getActiveProfiles()));
        System.out.println("Environment     : " + env.getProperty("app.environment"));
        System.out.println("City            : " + env.getProperty("users.city") + "  (profile file overrides it if set)");
        System.out.println("Name            : " + env.getProperty("users.name") + "  (from application.properties)");

        // Spring picks the DatabaseService bean that matches the active profile
        DatabaseService db = context.getBean(DatabaseService.class);
        System.out.println("Database bean   : " + db.describe());
    }
}
