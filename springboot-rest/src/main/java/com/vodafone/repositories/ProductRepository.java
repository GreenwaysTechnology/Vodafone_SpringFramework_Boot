package com.vodafone.repositories;

import com.vodafone.models.Product;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {

    // Mock data - no database yet
    private final List<Product> products = new ArrayList<>(List.of(
            new Product(1, "iPhone 16", 79999.0),
            new Product(2, "Samsung Galaxy S25", 74999.0),
            new Product(3, "Vodafone Router", 2999.0),
            new Product(4, "OnePlus 13", 64999.0)
    ));

    public List<Product> findAll() {
        return products;
    }

    // Every filter is optional: a null value means "don't filter on this"
    public List<Product> findByFilters(String name, Double minPrice, Double maxPrice) {
        return products.stream()
                // case-insensitive "contains" match, e.g. "phone" matches "iPhone 16"
                .filter(p -> name == null
                        || (p.getName() != null && p.getName().toLowerCase().contains(name.toLowerCase())))
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .toList();
    }

    public Optional<Product> findById(int id) {
        return products.stream()
                .filter(p -> p.getId() == id)
                .findFirst();
    }

    public Product save(Product product) {
        // Auto-generate id: highest existing id + 1
        int nextId = products.stream()
                .mapToInt(Product::getId)
                .max()
                .orElse(0) + 1;
        product.setId(nextId);
        products.add(product);
        return product;
    }

    public Optional<Product> update(int id, Product product) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == id) {
                product.setId(id);          // keep the id from the URL
                products.set(i, product);   // replace the existing product
                return Optional.of(product);
            }
        }
        return Optional.empty();            // no product with this id
    }

    public boolean deleteById(int id) {
        // true if a product was removed, false if no product had this id
        return products.removeIf(p -> p.getId() == id);
    }

}
