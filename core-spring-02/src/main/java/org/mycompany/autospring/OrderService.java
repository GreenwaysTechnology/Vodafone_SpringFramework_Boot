package org.mycompany.autospring;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// Found by @ComponentScan. Because Spring creates this object itself,
// it can call the constructor and pass in the CustomerService bean.
@Service
public class OrderService {

    private final CustomerService customerService;

    // Constructor injection. (With a single constructor, @Autowired is optional.)
    @Autowired
    public OrderService(CustomerService customerService) {
        this.customerService = customerService;
    }

    public String placeOrder(int customerId, String item) {
        return "Order for " + item + " placed by " + customerService.getCustomer(customerId);
    }
}
