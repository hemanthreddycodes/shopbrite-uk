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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    // Added for Slice 9
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;
    private Category sampleCategory;

    @BeforeEach
    void setUp() {

        sampleCategory = new Category();
        sampleCategory.setId(1L);
        sampleCategory.setName("Electronics");

        sampleProduct = new Product();
        sampleProduct.setId(1L);
        sampleProduct.setName("Sony Headphones");
        sampleProduct.setDescription("Premium wireless headphones");
        sampleProduct.setPrice(new BigDecimal("49.99"));
        sampleProduct.setImageUrl("https://example.com/headphones.jpg");
        sampleProduct.setDeleted(false);
        sampleProduct.setCategory(sampleCategory);
    }

    // ── Slice 1 & 2 Tests ──────────────────────────────

    @Test
    void getAllProducts_givenNoCategory_returnsPageOfProducts() {
        Page<Product> mockPage = new PageImpl<>(List.of(sampleProduct));
        when(productRepository.findByDeletedFalse(any())).thenReturn(mockPage);

        Page<ProductSummaryResponse> result =
                productService.getAllProducts(0, 10, null);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Sony Headphones", result.getContent().get(0).getName());
    }

    @Test
    void getAllProducts_givenCategory_returnsFilteredProducts() {
        Page<Product> mockPage = new PageImpl<>(List.of(sampleProduct));
        when(productRepository.findByDeletedFalseAndCategoryName(
                eq("Electronics"), any())).thenReturn(mockPage);

        Page<ProductSummaryResponse> result =
                productService.getAllProducts(0, 10, "Electronics");

        assertNotNull(result);
        assertEquals("Sony Headphones",
                result.getContent().get(0).getName());
    }

    @Test
    void getProductById_givenValidId_returnsProduct() {
        when(productRepository.findByIdAndDeletedFalse(1L))
                .thenReturn(Optional.of(sampleProduct));

        ProductSummaryResponse result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals("Sony Headphones", result.getName());
    }

    @Test
    void getProductById_givenInvalidId_throwsProductNotFoundException() {
        when(productRepository.findByIdAndDeletedFalse(99L))
                .thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () ->
                productService.getProductById(99L));
    }

    @Test
    void getProductDetail_givenValidId_returnsProductDetail() {
        when(productRepository.findByIdAndDeletedFalse(1L))
                .thenReturn(Optional.of(sampleProduct));

        ProductDetailResponse result = productService.getProductDetail(1L);

        assertNotNull(result);
        assertEquals("Sony Headphones", result.getName());
        assertEquals("Electronics", result.getCategoryName());
    }

    // ── Slice 9 Admin Tests ────────────────────────────

    // Test 6 — createProduct saves and returns new product
    @Test
    void createProduct_givenValidRequest_returnsProductDetail() {

        CreateProductRequest request = new CreateProductRequest();
        request.setName("New Product");
        request.setDescription("Description");
        request.setPrice(new BigDecimal("29.99"));
        request.setCategoryId(1L);
        request.setImageUrl("https://example.com/new.jpg");

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(sampleCategory));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(inv -> {
                    Product p = inv.getArgument(0);
                    p.setId(2L);
                    return p;
                });

        ProductDetailResponse result =
                productService.createProduct(request);

        assertNotNull(result);
        assertEquals("New Product", result.getName());
        assertEquals("Electronics", result.getCategoryName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    // Test 7 — updateProduct updates only provided fields
    @Test
    void updateProduct_givenValidRequest_returnsUpdatedProduct() {

        // Only updating price — name stays the same
        UpdateProductRequest request = new UpdateProductRequest();
        request.setPrice(new BigDecimal("59.99"));

        when(productRepository.findByIdAndDeletedFalse(1L))
                .thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ProductDetailResponse result =
                productService.updateProduct(1L, request);

        assertNotNull(result);
        // Price updated
        assertEquals(new BigDecimal("59.99"), result.getPrice());
        // Name unchanged
        assertEquals("Sony Headphones", result.getName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    // Test 8 — deleteProduct sets deleted flag to true
    @Test
    void deleteProduct_givenValidId_setsDeletedTrue() {

        when(productRepository.findByIdAndDeletedFalse(1L))
                .thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        productService.deleteProduct(1L);

        // Verify deleted flag was set to true
        assertTrue(sampleProduct.isDeleted());
        verify(productRepository, times(1)).save(sampleProduct);
    }
}