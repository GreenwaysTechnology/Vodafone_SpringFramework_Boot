package com.vodofone.spring.javaconfig;

import org.springframework.stereotype.Service;

// Registered as a bean in AppConfig via @Bean.
@Service
public class CustomerService {

    public String getCustomer(int id) {
        return "Customer-" + id;
    }
}
