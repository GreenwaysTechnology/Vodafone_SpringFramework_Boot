package org.mycompany.autospring;

import org.springframework.stereotype.Service;

// Found by @ComponentScan; bean name defaults to "customerService".
@Service
public class CustomerService {

    public String getCustomer(int id) {
        return "Customer-" + id;
    }
}
