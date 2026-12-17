package com.vodafone.repository;

import com.vodafone.entity.ProductDetail;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductDetailRepository extends JpaRepository<ProductDetail, Long> {

    // Load each detail's product in the same query instead of one extra query per detail.
    @Override
    @EntityGraph(attributePaths = "product")
    List<ProductDetail> findAll();
}
