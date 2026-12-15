package com.vodofone.spring.annotations;

import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class ComponentMain {
    public static void main(String[] args) {
        ConfigurableApplicationContext applicationContext =new ClassPathXmlApplicationContext("annotationsfull.xml");
        HelloService helloService= applicationContext.getBean(HelloService.class);
        System.out.println(helloService.sayHello());

    }
}
