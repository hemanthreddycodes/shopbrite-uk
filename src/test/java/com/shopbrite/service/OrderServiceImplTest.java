package com.shopbrite.service;

import com.shopbrite.dto.OrderDetailResponse;
import com.shopbrite.dto.OrderSummaryResponse;
import com.shopbrite.dto.UpdateOrderStatusRequest;
import com.shopbrite.enums.OrderStatus;
import com.shopbrite.exception.EmptyCartException;
import com.shopbrite.exception.OrderNotFoundException;
import com.shopbrite.model.*;
import com.shopbrite.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OrderItemRepository orderItemRepository;
    @Mock private CartRepository cartRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User testUser;
    private Product testProduct;
    private Cart testCart;
    private CartItem testCartItem;

    @BeforeEach
    void setUp() {

        // Test user
        testUser = new User();
        testUser.setId(1L);
        testUser.setFirstName("Hemanth");
        testUser.setEmail("hemanth@shopbrite.co.uk");

        // Test product
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Sony Headphones");
        testProduct.setPrice(new BigDecimal("49.99"));

        // Test cart item
        testCartItem = new CartItem();
        testCartItem.setId(1L);
        testCartItem.setProduct(testProduct);
        testCartItem.setQuantity(2);

        // Test cart with one item
        testCart = new Cart();
        testCart.setId(1L);
        testCart.setUser(testUser);
        testCart.setItems(new ArrayList<>(List.of(testCartItem)));
        testCartItem.setCart(testCart);
    }

    // Test 1 — Happy path — valid cart places order successfully
    @Test
    void placeOrder_givenValidCart_returnsOrderDetailResponse() {

        // Arrange
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(testCart));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(inv -> {
                    Order o = inv.getArgument(0);
                    o.setId(1L);
                    return o;
                });

        when(orderItemRepository.saveAll(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        when(cartRepository.save(any(Cart.class)))
                .thenReturn(testCart);

        // Act
        OrderDetailResponse response = orderService.placeOrder(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getItems().size());
        assertNotNull(response.getSubtotal());
        assertNotNull(response.getVatAmount());
        assertNotNull(response.getTotalAmount());

        // Verify order was saved
        verify(orderRepository, times(1)).save(any(Order.class));

        // Verify cart was cleared
        verify(cartRepository, times(1)).save(any(Cart.class));
        assertTrue(testCart.getItems().isEmpty());
    }

    // Test 2 — Empty cart throws EmptyCartException
    @Test
    void placeOrder_givenEmptyCart_throwsEmptyCartException() {

        // Arrange — cart exists but has no items
        testCart.setItems(new ArrayList<>());
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(testCart));

        // Act and Assert
        assertThrows(EmptyCartException.class, () ->
                orderService.placeOrder(1L));

        // Verify order was never saved
        verify(orderRepository, never()).save(any());
    }

    // Test 3 — No cart exists throws EmptyCartException
    @Test
    void placeOrder_givenNoCart_throwsEmptyCartException() {

        // Arrange — no cart found at all
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(EmptyCartException.class, () ->
                orderService.placeOrder(1L));

        // Verify order was never saved
        verify(orderRepository, never()).save(any());
    }

    // Test 4 — getUserOrders returns list of orders
    @Test
    void getUserOrders_givenValidUser_returnsOrderList() {

        // Arrange
        Order order = new Order();
        order.setId(1L);
        order.setUser(testUser);
        order.setSubtotal(new BigDecimal("99.98"));
        order.setVatAmount(new BigDecimal("20.00"));
        order.setTotalAmount(new BigDecimal("119.98"));
        order.setItems(new ArrayList<>());

        when(orderRepository.findByUserId(1L))
                .thenReturn(List.of(order));

        // Act
        List<OrderSummaryResponse> response =
                orderService.getUserOrders(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(new BigDecimal("119.98"),
                response.get(0).getTotalAmount());
    }

    // Test 5 — getOrderById throws when order not found
    @Test
    void getOrderById_givenInvalidOrderId_throwsOrderNotFoundException() {

        // Arrange
        when(orderRepository.findByIdAndUserId(99L, 1L))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(OrderNotFoundException.class, () ->
                orderService.getOrderById(1L, 99L));
    }



    // Test 6 — getAllOrders returns all orders when no filter
    @Test
    void getAllOrders_givenNoStatus_returnsAllOrders() {

        // Arrange
        Order order = new Order();
        order.setId(1L);
        order.setUser(testUser);
        order.setSubtotal(new BigDecimal("99.98"));
        order.setVatAmount(new BigDecimal("20.00"));
        order.setTotalAmount(new BigDecimal("119.98"));
        order.setItems(new ArrayList<>());

        when(orderRepository.findAll())
                .thenReturn(List.of(order));

        // Act
        List<OrderSummaryResponse> response =
                orderService.getAllOrders(null);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.size());
        verify(orderRepository, times(1)).findAll();
    }

    // Test 7 — updateOrderStatus updates correctly
    @Test
    void updateOrderStatus_givenValidOrder_updatesStatus() {

        // Arrange
        Order order = new Order();
        order.setId(1L);
        order.setUser(testUser);
        order.setSubtotal(new BigDecimal("99.98"));
        order.setVatAmount(new BigDecimal("20.00"));
        order.setTotalAmount(new BigDecimal("119.98"));
        order.setItems(new ArrayList<>());
        order.setStatus(OrderStatus.PENDING);

        UpdateOrderStatusRequest request =
                new UpdateOrderStatusRequest();
        request.setStatus(OrderStatus.SHIPPED);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        OrderDetailResponse response =
                orderService.updateOrderStatus(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        verify(orderRepository, times(1)).save(order);
    }

}