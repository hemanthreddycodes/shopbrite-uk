package com.shopbrite.controller;

import com.shopbrite.dto.ProductDetailResponse;
import com.shopbrite.dto.ProductSummaryResponse;
import com.shopbrite.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    // We talk to the service layer, never the repository directly
    private final ProductService productService;

    // Spring injects the service here automatically
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET /api/products
    // Optional query params: ?page=0&size=20&category=Electronics
    @GetMapping
    public ResponseEntity<Page<ProductSummaryResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category) {

        Page<ProductSummaryResponse> products = productService.getAllProducts(page, size, category);

        return ResponseEntity.ok(products);
    }

    // GET /api/products/5
    @GetMapping("/{id}")
    public ResponseEntity<ProductSummaryResponse> getProductById(@PathVariable Long id) {

        ProductSummaryResponse product = productService.getProductById(id);

        return ResponseEntity.ok(product);
    }

    // GET /api/products/5/detail
// Returns full product detail including description
    @GetMapping("/{id}/detail")
    public ResponseEntity<ProductDetailResponse> getProductDetail(@PathVariable Long id) {

        ProductDetailResponse product = productService.getProductDetail(id);

        return ResponseEntity.ok(product);
    }
}