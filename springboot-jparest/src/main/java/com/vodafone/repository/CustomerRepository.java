package com.vodafone.repository;

import com.vodafone.entity.Customer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Load each customer's orders in the same query instead of one extra query per customer.
    @Override
    @EntityGraph(attributePaths = "orders")
    List<Customer> findAll();

    @Override
    @EntityGraph(attributePaths = "orders")
    Optional<Customer> findById(Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
