package com.vodofone.spring.extensions;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class PropertyMain {
    public static void main(String[] args) {
        ApplicationContext context = new ClassPathXmlApplicationContext("propertyplaceholder.xml");
        Customer customer = context.getBean(Customer.class);
        System.out.println(customer);
    }
}
