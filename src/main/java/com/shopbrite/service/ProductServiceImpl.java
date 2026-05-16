package com.shopbrite.service;

import com.shopbrite.dto.CreateProductRequest;
import com.shopbrite.dto.ProductDetailResponse;
import com.shopbrite.dto.ProductSummaryResponse;
import com.shopbrite.dto.UpdateProductRequest;
import com.shopbrite.exception.ProductNotFoundException;
import com.shopbrite.model.Category;
import com.shopbrite.model.Product;
import com.shopbrite.repository.CategoryRepository;
import com.shopbrite.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

    // We need the product repository to talk to the database
    private final ProductRepository productRepository;

    private final CategoryRepository categoryRepository;



    // Spring will automatically inject the repository here
    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Get all products — optionally filtered by category
    @Override
    public Page<ProductSummaryResponse> getAllProducts(int page, int size, String category) {

        // Tell the database which page we want and how many items per page
        Pageable pageable = PageRequest.of(page, size);

        Page<Product> products;

        // If the user passed a category, filter by it
        // Otherwise just return everything that isn't deleted
        if (category != null && !category.isEmpty()) {
            products = productRepository
                    .findByDeletedFalseAndCategoryName(category, pageable);
        } else {
            products = productRepository
                    .findByDeletedFalse(pageable);
        }

        // Convert each Product entity into a ProductSummaryResponse DTO
        // We never send the raw entity back to the client
        return products.map(product -> new ProductSummaryResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getImageUrl()
        ));
    }

    // Get a single product by its ID
    @Override
    public ProductSummaryResponse getProductById(Long id) {

        // Try to find the product — if it doesn't exist or is deleted, throw an exception
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        // Convert it to a DTO and return it
        return new ProductSummaryResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getImageUrl()
        );
    }

    // Get full product detail for the single product page
    @Override
    public ProductDetailResponse getProductDetail(Long id) {

        // Try to find the product — throw exception if not found or deleted
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        // Convert to detail DTO — includes description this time
        return new ProductDetailResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getImageUrl()
        );
    }

    // Admin — Create a new product
    @Override
    @Transactional
    public ProductDetailResponse createProduct(CreateProductRequest request) {

        // Find the category — throw 404 if not found
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException(
                        "Category not found with id: " + request.getCategoryId()
                ));

        // Build new product
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);
        product.setDeleted(false);
        product.setCreatedAt(java.time.LocalDateTime.now());

        // Save and return
        Product savedProduct = productRepository.save(product);
        return buildProductDetailResponse(savedProduct);
    }

    // Admin — Update an existing product
    @Override
    @Transactional
    public ProductDetailResponse updateProduct(Long id, UpdateProductRequest request) {

        // Find product — throw 404 if not found or deleted
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        // Only update fields that are not null
        // Admin can update just price without sending all other fields
        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException(
                            "Category not found with id: " + request.getCategoryId()
                    ));
            product.setCategory(category);
        }

        // Save and return updated product
        Product updatedProduct = productRepository.save(product);
        return buildProductDetailResponse(updatedProduct);
    }

    // Admin — Soft delete a product
    @Override
    @Transactional
    public void deleteProduct(Long id) {

        // Find product — throw 404 if not found
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + id
                ));

        // Set deleted flag to true — never physically delete
        product.setDeleted(true);
        productRepository.save(product);
    }

    // Private helper — builds ProductDetailResponse from Product entity
    private ProductDetailResponse buildProductDetailResponse(Product product) {
        return new ProductDetailResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory() != null
                        ? product.getCategory().getName() : null,
                product.getImageUrl()
        );
    }
}