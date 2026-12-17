package com.vodafone.service;

import com.vodafone.dto.ProductDetailResponse;
import com.vodafone.entity.Product;
import com.vodafone.entity.ProductDetail;
import com.vodafone.exception.ProductNotFoundException;
import com.vodafone.repository.ProductDetailRepository;
import com.vodafone.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductDetailRepository productDetailRepository;

    public ProductService(ProductRepository productRepository,
                          ProductDetailRepository productDetailRepository) {
        this.productRepository = productRepository;
        this.productDetailRepository = productDetailRepository;
    }

    public List<ProductDetailResponse> getAllProductDetails() {
        return productDetailRepository.findAll().stream()
                .map(ProductDetailResponse::from)
                .toList();
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public Product createProduct(Product product) {
        product.setId(null); // always insert a new row; the database assigns the id
        if (product.getDetail() != null) {
            product.getDetail().setId(null);
            product.setDetail(product.getDetail()); // link detail -> product
        }
        return productRepository.save(product); // cascade also saves the detail
    }

    @Transactional
    public Product updateProduct(Long id, Product product) {
        Product existing = getProductById(id);
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());

        ProductDetail newDetail = product.getDetail();
        ProductDetail currentDetail = existing.getDetail();
        if (newDetail == null) {
            existing.setDetail(null); // orphanRemoval deletes the old detail row
        } else if (currentDetail == null) {
            newDetail.setId(null);
            existing.setDetail(newDetail);
        } else {
            currentDetail.setDescription(newDetail.getDescription());
            currentDetail.setManufacturer(newDetail.getManufacturer());
            currentDetail.setWarrantyMonths(newDetail.getWarrantyMonths());
        }
        return existing; // changes are saved automatically when the transaction commits
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }
}
