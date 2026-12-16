package com.vadafone.spring.conditional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

// Condition met: an Engine bean exists, so Car IS created
@Service
@ConditionalOnBean(Engine.class)
public class Car {

    @Autowired
    private Engine engine;

    public Car() {
        System.out.println("Car bean created (Engine bean was found)");
    }

    public String drive() {
        return engine.start() + ", Car is moving";
    }
}
