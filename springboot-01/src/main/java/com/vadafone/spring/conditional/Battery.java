package com.vadafone.spring.conditional;

import org.springframework.stereotype.Service;

// Battery is NOT a bean because @Service is commented out.
// Uncomment the next line to see ElectricCar get created.
//@Service
public class Battery {

    public Battery() {
        System.out.println("Battery bean created");
    }

    public String charge() {
        return "Battery charged";
    }
}
