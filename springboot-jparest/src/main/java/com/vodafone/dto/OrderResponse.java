package com.vodafone.dto;

import com.vodafone.entity.Order;
import com.vodafone.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/** An order together with the id and name of the customer who placed it. */
public record OrderResponse(
        Long id,
        LocalDate orderDate,
        BigDecimal totalAmount,
        OrderStatus status,
        Long customerId,
        String customerName) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getOrderDate(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCustomer().getId(),
                order.getCustomer().getName());
    }
}
