package com.vodofone.spring.annotations;

import org.springframework.stereotype.Component;

@Component
public class Message {
    public String getMessage(){
        return  "Hello Message!!";
    }
}
