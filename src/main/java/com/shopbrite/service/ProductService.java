package com.shopbrite.service;

import com.shopbrite.dto.CreateProductRequest;
import com.shopbrite.dto.ProductDetailResponse;
import com.shopbrite.dto.ProductSummaryResponse;
import com.shopbrite.dto.UpdateProductRequest;
import org.springframework.data.domain.Page;

public interface ProductService {

    // Slice 1 — returns a summary list
    Page<ProductSummaryResponse> getAllProducts(int page, int size, String category);

    // Slice 1 — used internally, returns summary
    ProductSummaryResponse getProductById(Long id);

    // Slice 2 — returns full detail for single product page
    ProductDetailResponse getProductDetail(Long id);

    // Slice 9 — new admin methods
    ProductDetailResponse createProduct(CreateProductRequest request);
    ProductDetailResponse updateProduct(Long id, UpdateProductRequest request);
    void deleteProduct(Long id);
}