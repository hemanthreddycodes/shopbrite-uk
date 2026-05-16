package com.shopbrite.controller;

import com.shopbrite.dto.CreateProductRequest;
import com.shopbrite.dto.ProductDetailResponse;
import com.shopbrite.dto.UpdateProductRequest;
import com.shopbrite.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/products")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    // POST /api/admin/products
    // Create a new product
    @PostMapping
    public ResponseEntity<ProductDetailResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        ProductDetailResponse response =
                productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT /api/admin/products/{id}
    // Update an existing product
    @PutMapping("/{id}")
    public ResponseEntity<ProductDetailResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request) {

        ProductDetailResponse response =
                productService.updateProduct(id, request);
        return ResponseEntity.ok(response);
    }

    // DELETE /api/admin/products/{id}
    // Soft delete a product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}