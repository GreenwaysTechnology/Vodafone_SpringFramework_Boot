package com.vodafone.controllers;

import com.vodafone.dto.ProductDTO;
import com.vodafone.exceptions.ErrorResponse;
import com.vodafone.exceptions.ResourceNotFoundException;
import com.vodafone.services.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Products", description = "Create, read, update and delete products")
public class ProductController {

    @Autowired
    private ProductService productService;

    //GET http://localhost:8080/api/products
    //GET http://localhost:8080/api/products?name=iphone
    //GET http://localhost:8080/api/products?minPrice=10000&maxPrice=70000
    //GET http://localhost:8080/api/products?name=s&minPrice=70000
    @GetMapping
    @Operation(summary = "Get all products",
            description = "Returns all products. Every filter is optional and filters can be combined.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of products (empty if none match)"),
            @ApiResponse(responseCode = "400", description = "Invalid filter value, e.g. negative price",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<ProductDTO> getAllProducts(@Parameter(description = "Part of the product name, case-insensitive", example = "iphone")
                                           @RequestParam(required = false) String name,
                                           @Parameter(description = "Minimum price", example = "10000")
                                           @RequestParam(required = false)
                                           @PositiveOrZero(message = "minPrice cannot be negative") Double minPrice,
                                           @Parameter(description = "Maximum price", example = "70000")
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
    @Operation(summary = "Get a product by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "400", description = "Invalid id, e.g. 0 or not a number",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No product with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ProductDTO> getProductById(
            @Parameter(description = "Product id", example = "1")
            @PathVariable @Positive(message = "Product id must be greater than 0") int id) {
        ProductDTO product = productService.getProductById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return ResponseEntity.ok(product);
    }

    //POST http://localhost:8080/api/products
    @PostMapping
    @Operation(summary = "Create a product",
            description = "The id is assigned by the server; any id in the body is ignored.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid JSON",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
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
    @Operation(summary = "Update a product",
            description = "Replaces the product's name and price. Both fields are required.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated"),
            @ApiResponse(responseCode = "400", description = "Invalid id, validation failed or invalid JSON",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No product with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ProductDTO> updateProduct(
            @Parameter(description = "Id of the product to update", example = "1")
            @PathVariable @Positive(message = "Product id must be greater than 0") int id,
            @Valid @RequestBody ProductDTO productDTO) {
        ProductDTO updated = productService.updateProduct(id, productDTO)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cannot update. Product not found with id: " + id));   // 404 via GlobalExceptionHandler
        return ResponseEntity.ok(updated);                                     // 200 OK with updated product
    }

    //DELETE http://localhost:8080/api/products/1
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid id, e.g. 0 or not a number",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "No product with this id",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Id of the product to delete", example = "1")
            @PathVariable @Positive(message = "Product id must be greater than 0") int id) {
        if (!productService.deleteProduct(id)) {
            throw new ResourceNotFoundException(
                    "Cannot delete. Product not found with id: " + id);         // 404 via GlobalExceptionHandler
        }
        return ResponseEntity.noContent().build();                             // 204 No Content - deleted
    }
}
