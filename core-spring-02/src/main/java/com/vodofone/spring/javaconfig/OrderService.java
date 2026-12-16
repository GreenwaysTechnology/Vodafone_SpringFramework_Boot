package com.vodofone.spring.javaconfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// Registered as a bean in AppConfig via @Bean.
// CustomerService is injected by Spring through @Autowired (field injection).
@Service
public class OrderService {

    @Autowired
    private CustomerService customerService;

    public String placeOrder(int customerId, String item) {
        return "Order for " + item + " placed by " + customerService.getCustomer(customerId);
    }
}
