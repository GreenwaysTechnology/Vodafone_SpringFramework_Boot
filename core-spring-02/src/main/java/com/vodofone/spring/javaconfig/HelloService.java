package com.vodofone.spring.javaconfig;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
public class HelloService {

    public String sayHello(){
        return "Hello";
    }
}
