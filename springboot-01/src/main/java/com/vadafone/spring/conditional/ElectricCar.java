package com.vadafone.spring.conditional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

// Condition NOT met: no Battery bean exists, so ElectricCar is skipped
@Service
@ConditionalOnBean(Battery.class)
public class ElectricCar {

    @Autowired
    private Battery battery;

    public ElectricCar() {
        System.out.println("ElectricCar bean created (Battery bean was found)");
    }

    public String drive() {
        return battery.charge() + ", ElectricCar is moving";
    }
}
