package com.vadafone.spring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UserService {

    // Values are injected from application.properties using @Value
    @Value("${users.name}")
    private String name;

    @Value("${users.email}")
    private String email;

    @Value("${users.city}")
    private String city;

    @Value("${users.state}")
    private String state;

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCity() { return city; }
    public String getState() { return state; }

    @Override
    public String toString() {
        return "UserDb [name=" + name + ", email=" + email + ", city=" + city + ", state=" + state + "]";
    }
}
