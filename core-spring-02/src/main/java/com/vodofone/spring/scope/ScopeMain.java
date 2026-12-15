package com.vodofone.spring.scope;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class ScopeMain {
    public static void main(String[] args) {
        ApplicationContext context = new ClassPathXmlApplicationContext("beans.xml");
        GreeterService greeterService1 = context.getBean(GreeterService.class);
        System.out.println(greeterService1.hashCode());
        GreeterService greeterService2 = context.getBean(GreeterService.class);
        System.out.println(greeterService2.hashCode());
    }
}
