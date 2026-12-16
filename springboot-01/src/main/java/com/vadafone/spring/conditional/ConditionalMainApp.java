package com.vadafone.spring.conditional;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ConditionalMainApp {
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ConditionalMainApp.class, args);

        System.out.println("Is Car bean present?         " + context.containsBean("car"));
        System.out.println("Is ElectricCar bean present? " + context.containsBean("electricCar"));

        if (context.containsBean("car")) {
            System.out.println(context.getBean(Car.class).drive());
        }
        if (context.containsBean("electricCar")) {
            System.out.println(context.getBean(ElectricCar.class).drive());
        }
    }
}
