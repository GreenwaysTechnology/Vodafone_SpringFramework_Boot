package com.vodafone.services;

import com.vodafone.dto.ProductDTO;
import com.vodafone.models.Product;
import com.vodafone.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<ProductDTO> getAllProducts(String name, Double minPrice, Double maxPrice) {
        // blank name (e.g. ?name=) is treated the same as no name
        if (name != null && name.isBlank()) {
            name = null;
        }

        return productRepository.findByFilters(name, minPrice, maxPrice)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public Optional<ProductDTO> getProductById(int id) {
        return productRepository.findById(id)
                .map(this::toDTO);
    }

    public ProductDTO createProduct(ProductDTO productDTO) {
        Product saved = productRepository.save(toModel(productDTO));
        return toDTO(saved);
    }

    public Optional<ProductDTO> updateProduct(int id, ProductDTO productDTO) {
        return productRepository.update(id, toModel(productDTO))
                .map(this::toDTO);
    }

    public boolean deleteProduct(int id) {
        return productRepository.deleteById(id);
    }

    // Model -> DTO
    private ProductDTO toDTO(Product product) {
        return new ProductDTO(product.getId(), product.getName(), product.getPrice());
    }

    // DTO -> Model
    private Product toModel(ProductDTO dto) {
        // id may be null in the request body; the repository sets the real id
        int id = dto.getId() != null ? dto.getId() : 0;
        return new Product(id, dto.getName(), dto.getPrice());
    }
}
