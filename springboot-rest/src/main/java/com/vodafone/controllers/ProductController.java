package com.vodafone.controllers;

import com.vodafone.dto.ProductDTO;
import com.vodafone.exceptions.ResourceNotFoundException;
import com.vodafone.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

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
                                           @RequestParam(required = false)
                                           @PositiveOrZero(message = "minPrice cannot be negative") Double minPrice,
                                           @RequestParam(required = false)
                                           @PositiveOrZero(message = "maxPrice cannot be negative") Double maxPrice) {
        return productService.getAllProducts(name, minPrice, maxPrice);
    }

    //GET http://localhost:8080/api/products/1
//    @GetMapping("/{id}")
//    public ResponseEntity<ProductDTO> getProductById(@PathVariable int id) {
//        return productService.getProductById(id)
//                .map(ResponseEntity::ok)                       // 200 OK with product
//                .orElse(ResponseEntity.notFound().build());    // 404 if id not found
//    }

    //GET http://localhost:8080/api/products/1
    // Throws ResponseStatusException (404) with an error message when the id is not found
//    @GetMapping("/{id}")
//    public ProductDTO getProductById(@PathVariable int id) {
//        return productService.getProductById(id)
//                .orElseThrow(() -> new ResponseStatusException(
//                        HttpStatus.NOT_FOUND,
//                        "Product not found with id: " + id));
//    }

    //GET http://localhost:8080/api/products/1
    // Throws ResourceNotFoundException; GlobalExceptionHandler turns it into a 404 with this message
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(
            @PathVariable @Positive(message = "Product id must be greater than 0") int id) {
        ProductDTO product = productService.getProductById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return ResponseEntity.ok(product);
    }

    //POST http://localhost:8080/api/products
    @PostMapping
    // @Valid checks the annotations on ProductDTO; failures return 400 via GlobalExceptionHandler
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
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
    @PatchMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable @Positive(message = "Product id must be greater than 0") int id,
            @Valid @RequestBody ProductDTO productDTO) {
        ProductDTO updated = productService.updateProduct(id, productDTO)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cannot update. Product not found with id: " + id));   // 404 via GlobalExceptionHandler
        return ResponseEntity.ok(updated);                                     // 200 OK with updated product
    }

    //DELETE http://localhost:8080/api/products/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable @Positive(message = "Product id must be greater than 0") int id) {
        if (!productService.deleteProduct(id)) {
            throw new ResourceNotFoundException(
                    "Cannot delete. Product not found with id: " + id);         // 404 via GlobalExceptionHandler
        }
        return ResponseEntity.noContent().build();                             // 204 No Content - deleted
    }
}
