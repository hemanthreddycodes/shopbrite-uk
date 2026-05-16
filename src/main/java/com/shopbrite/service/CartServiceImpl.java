package com.shopbrite.service;

import com.shopbrite.dto.AddToCartRequest;
import com.shopbrite.dto.CartItemResponse;
import com.shopbrite.dto.CartResponse;
import com.shopbrite.dto.UpdateCartItemRequest;
import com.shopbrite.exception.CartItemNotFoundException;
import com.shopbrite.exception.ProductNotFoundException;
import com.shopbrite.model.Cart;
import com.shopbrite.model.CartItem;
import com.shopbrite.model.Product;
import com.shopbrite.model.User;
import com.shopbrite.repository.CartItemRepository;
import com.shopbrite.repository.CartRepository;
import com.shopbrite.repository.ProductRepository;
import com.shopbrite.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // VAT rate — 20% as per UK law
    private static final BigDecimal VAT_RATE = new BigDecimal("0.20");

    public CartServiceImpl(CartRepository cartRepository,
                           CartItemRepository cartItemRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository) {
        this.cartRepository     = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository  = productRepository;
        this.userRepository     = userRepository;
    }

    // Get the current user's cart
    // If no cart exists yet, return an empty cart response
    @Override
    public CartResponse getCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId).orElse(null);

        if (cart == null || cart.getItems().isEmpty()) {
            return new CartResponse(List.of(),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        return buildCartResponse(cart);
    }

    // Add a product to the cart
    // If cart doesn't exist — create it
    // If product already in cart — increment quantity
    // If product not in cart — add new CartItem
    @Override
    @Transactional
    public CartResponse addItem(Long userId, AddToCartRequest request) {

        // Step 1 — Find the product (throw 404 if not found or deleted)
        Product product = productRepository
                .findByIdAndDeletedFalse(request.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + request.getProductId()
                ));

        // Step 2 — Find or create the cart for this user
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    // Cart doesn't exist — create a new one
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException(
                                    "User not found with id: " + userId
                            ));
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        // Step 3 — Check if product is already in cart
        CartItem existingItem = cartItemRepository
                .findByProductIdAndCartId(product.getId(), cart.getId())
                .orElse(null);

        if (existingItem != null) {
            // Product already in cart — just increase quantity
            existingItem.setQuantity(
                    existingItem.getQuantity() + request.getQuantity()
            );
            cartItemRepository.save(existingItem);
        } else {
            // Product not in cart — add new CartItem
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(request.getQuantity());
            cartItemRepository.save(newItem);
            cart.getItems().add(newItem);
        }

        return buildCartResponse(cart);
    }

    // Update the quantity of a specific cart item
    @Override
    @Transactional
    public CartResponse updateItem(Long userId, Long cartItemId,
                                   UpdateCartItemRequest request) {

        // Find the user's cart first
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new CartItemNotFoundException(
                        "Cart not found for user"
                ));

        // Find the item — must belong to THIS user's cart
        CartItem item = cartItemRepository
                .findByIdAndCartId(cartItemId, cart.getId())
                .orElseThrow(() -> new CartItemNotFoundException(
                        "Cart item not found with id: " + cartItemId
                ));

        // Update the quantity
        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);

        return buildCartResponse(cart);
    }

    // Remove a single item from the cart
    @Override
    @Transactional
    public void removeItem(Long userId, Long cartItemId) {

        // Find the user's cart
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new CartItemNotFoundException(
                        "Cart not found for user"
                ));

        // Find the item — must belong to THIS user's cart
        CartItem item = cartItemRepository
                .findByIdAndCartId(cartItemId, cart.getId())
                .orElseThrow(() -> new CartItemNotFoundException(
                        "Cart item not found with id: " + cartItemId
                ));

        // Remove from cart and delete from database
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
    }

    // ── Private helper methods ─────────────────────────

    // Build CartResponse from a Cart entity
    // Calculates line totals, subtotal, VAT, and grand total
    private CartResponse buildCartResponse(Cart cart) {

        // Convert each CartItem to CartItemResponse DTO
        List<CartItemResponse> itemResponses = cart.getItems()
                .stream()
                .map(this::buildCartItemResponse)
                .collect(Collectors.toList());

        // Calculate subtotal — sum of all line totals
        BigDecimal subtotal = itemResponses.stream()
                .map(CartItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate VAT — 20% of subtotal
        BigDecimal vatAmount = subtotal
                .multiply(VAT_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        // Calculate grand total — subtotal + VAT
        BigDecimal totalAmount = subtotal.add(vatAmount);

        return new CartResponse(itemResponses, subtotal, vatAmount, totalAmount);
    }

    // Convert a single CartItem to CartItemResponse DTO
    private CartItemResponse buildCartItemResponse(CartItem item) {

        BigDecimal unitPrice = item.getProduct().getPrice();
        int quantity         = item.getQuantity();

        // Line total = unit price x quantity
        BigDecimal lineTotal = unitPrice
                .multiply(new BigDecimal(quantity))
                .setScale(2, RoundingMode.HALF_UP);

        return new CartItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                unitPrice,
                quantity,
                lineTotal
        );
    }
}