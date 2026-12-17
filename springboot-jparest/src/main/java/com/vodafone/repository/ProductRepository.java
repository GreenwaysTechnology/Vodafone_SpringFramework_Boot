package com.vodafone.repository;

import com.vodafone.entity.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Load each product's detail in the same query (LEFT JOIN) instead of one extra query per product.
    @Override
    @EntityGraph(attributePaths = "detail")
    List<Product> findAll();

    @Override
    @EntityGraph(attributePaths = "detail")
    Optional<Product> findById(Long id);
}
