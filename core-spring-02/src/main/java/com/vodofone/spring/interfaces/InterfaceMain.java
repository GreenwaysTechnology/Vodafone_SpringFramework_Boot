package com.vodofone.spring.interfaces;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class InterfaceMain {
    public static void main(String[] args) {
        ApplicationContext applicationContext = new ClassPathXmlApplicationContext("beans.xml");
        CustomerDAO customerDAO = applicationContext.getBean(CustomerDAO.class);
        System.out.println(customerDAO.getRepository().listAll());
    }
}
