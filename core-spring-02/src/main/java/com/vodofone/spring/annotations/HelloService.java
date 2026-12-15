package com.vodofone.spring.annotations;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class HelloService {

    @Autowired
    private Message message;

    public String sayHello() {
        return message.getMessage();
    }
}
