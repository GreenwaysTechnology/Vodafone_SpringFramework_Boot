package com.vodafone.controllers;

import com.vodafone.dto.ProductDTO;
import com.vodafone.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//http://localhost:8080/api/products
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    //GET http://localhost:8080/api/products
    //GET http://localhost:8080/api/products?name=iphone
    //GET http://localhost:8080/api/products?minPrice=10000&maxPrice=70000
    //GET http://localhost:8080/api/products?name=s&minPrice=70000
    @GetMapping
    public List<ProductDTO> getAllProducts(@RequestParam(required = false) String name,
                                           @RequestParam(required = false) Double minPrice,
                                           @RequestParam(required = false) Double maxPrice) {
        return productService.getAllProducts(name, minPrice, maxPrice);
    }

    //GET http://localhost:8080/api/products/1
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable int id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)                       // 200 OK with product
                .orElse(ResponseEntity.notFound().build());    // 404 if id not found
    }

    //POST http://localhost:8080/api/products
    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@RequestBody ProductDTO productDTO) {
        ProductDTO created = productService.createProduct(productDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED).
                header("companyName", "vodafone").body(created);
    }
//    @PostMapping
//    public ProductDTO createProduct(@RequestBody ProductDTO productDTO) {
//        ProductDTO created = productService.createProduct(productDTO);
//        return created;
//    }

    //PUT http://localhost:8080/api/products/1
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable int id, @RequestBody ProductDTO productDTO) {
        return productService.updateProduct(id, productDTO)
                .map(ResponseEntity::ok)                       // 200 OK with updated product
                .orElse(ResponseEntity.notFound().build());    // 404 if id not found
    }

    //DELETE http://localhost:8080/api/products/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable int id) {
        if (productService.deleteProduct(id)) {
            return ResponseEntity.noContent().build();     // 204 No Content - deleted
        }
        return ResponseEntity.notFound().build();          // 404 if id not found
    }
}
