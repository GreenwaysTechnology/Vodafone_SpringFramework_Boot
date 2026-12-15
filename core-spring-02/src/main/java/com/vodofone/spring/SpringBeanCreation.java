package com.vodofone.spring;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class SpringBeanCreation {
    public static void main(String[] args) {
//        Spring Container
        ApplicationContext applicationContext = new ClassPathXmlApplicationContext("beans.xml");
        Customer customer = applicationContext.getBean(Customer.class);
        System.out.println(customer.getID() + customer.getName());
//        Employee details
        Employee employee = applicationContext.getBean(Employee.class);
        System.out.println(employee);
    }
}
