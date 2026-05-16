package com.shopbrite.service;

import com.shopbrite.dto.AddToCartRequest;
import com.shopbrite.dto.CartResponse;
import com.shopbrite.exception.CartItemNotFoundException;
import com.shopbrite.exception.ProductNotFoundException;
import com.shopbrite.model.Cart;
import com.shopbrite.model.CartItem;
import com.shopbrite.model.Category;
import com.shopbrite.model.Product;
import com.shopbrite.model.User;
import com.shopbrite.repository.CartItemRepository;
import com.shopbrite.repository.CartRepository;
import com.shopbrite.repository.ProductRepository;
import com.shopbrite.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock private CartRepository cartRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private User testUser;
    private Product testProduct;
    private Cart testCart;

    @BeforeEach
    void setUp() {

        // Test user
        testUser = new User();
        testUser.setId(1L);
        testUser.setFirstName("Hemanth");
        testUser.setEmail("hemanth@shopbrite.co.uk");

        // Test product
        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Sony Headphones");
        testProduct.setPrice(new BigDecimal("49.99"));
        testProduct.setDeleted(false);
        testProduct.setCategory(category);

        // Test cart — starts empty
        testCart = new Cart();
        testCart.setId(1L);
        testCart.setUser(testUser);
        testCart.setItems(new ArrayList<>());
    }

    // Test 1 — getCart returns empty cart when no cart exists
    @Test
    void getCart_givenNoCart_returnsEmptyCartResponse() {

        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        CartResponse response = cartService.getCart(1L);

        assertNotNull(response);
        assertTrue(response.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, response.getSubtotal());
        assertEquals(BigDecimal.ZERO, response.getVatAmount());
        assertEquals(BigDecimal.ZERO, response.getTotalAmount());
    }

    // Test 2 — addItem creates new cart when none exists
    @Test
    void addItem_givenNoExistingCart_createsCartAndAddsItem() {

        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        when(productRepository.findByIdAndDeletedFalse(1L))
                .thenReturn(Optional.of(testProduct));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.empty());
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(testUser));
        when(cartRepository.save(any(Cart.class)))
                .thenReturn(testCart);
        when(cartItemRepository.findByProductIdAndCartId(1L, 1L))
                .thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        CartResponse response = cartService.addItem(1L, request);

        assertNotNull(response);
        verify(cartRepository, times(1)).save(any(Cart.class));
        verify(cartItemRepository, times(1)).save(any(CartItem.class));
    }

    // Test 3 — addItem increments quantity if product already in cart
    @Test
    void addItem_givenProductAlreadyInCart_incrementsQuantity() {

        // Existing item already in cart with quantity 1
        CartItem existingItem = new CartItem();
        existingItem.setId(1L);
        existingItem.setProduct(testProduct);
        existingItem.setCart(testCart);
        existingItem.setQuantity(1);
        testCart.getItems().add(existingItem);

        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        when(productRepository.findByIdAndDeletedFalse(1L))
                .thenReturn(Optional.of(testProduct));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(testCart));
        when(cartItemRepository.findByProductIdAndCartId(1L, 1L))
                .thenReturn(Optional.of(existingItem));
        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        cartService.addItem(1L, request);

        // Quantity should now be 1 + 2 = 3
        assertEquals(3, existingItem.getQuantity());
        verify(cartItemRepository, times(1)).save(existingItem);
    }

    // Test 4 — addItem throws 404 when product not found
    @Test
    void addItem_givenInvalidProduct_throwsProductNotFoundException() {

        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(99L);
        request.setQuantity(1);

        when(productRepository.findByIdAndDeletedFalse(99L))
                .thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () ->
                cartService.addItem(1L, request));

        verify(cartRepository, never()).save(any());
    }

    // Test 5 — removeItem throws exception when item not in cart
    @Test
    void removeItem_givenInvalidCartItemId_throwsCartItemNotFoundException() {

        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(testCart));
        when(cartItemRepository.findByIdAndCartId(99L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(CartItemNotFoundException.class, () ->
                cartService.removeItem(1L, 99L));
    }
}