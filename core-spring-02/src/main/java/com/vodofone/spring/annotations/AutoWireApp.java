package com.vodofone.spring.annotations;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class AutoWireApp {
    public static void main(String[] args) {
        ConfigurableApplicationContext applicationContext =new ClassPathXmlApplicationContext("annotationscanner.xml");
        applicationContext.registerShutdownHook();

        Customer customer = applicationContext.getBean(Customer.class);

        System.out.println(customer.getAddress().getCity() + " " + customer.getName());


    }
}
