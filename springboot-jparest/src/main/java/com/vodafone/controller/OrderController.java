package com.vodafone.controller;

import com.vodafone.dto.OrderResponse;
import com.vodafone.service.CustomerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Shows the relationship from the "many" side: every order with the customer it belongs to. */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CustomerService customerService;

    public OrderController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return customerService.getAllOrders();
    }
}
