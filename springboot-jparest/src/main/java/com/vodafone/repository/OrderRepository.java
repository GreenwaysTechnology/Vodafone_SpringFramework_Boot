package com.vodafone.repository;

import com.vodafone.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Load each order's customer in the same query instead of one extra query per order.
    @Override
    @EntityGraph(attributePaths = "customer")
    List<Order> findAll();

    // Derived query: "customer.id" is navigated through the relationship
    List<Order> findByCustomerIdOrderByOrderDateDescIdAsc(Long customerId);

    Optional<Order> findByIdAndCustomerId(Long id, Long customerId);
}
