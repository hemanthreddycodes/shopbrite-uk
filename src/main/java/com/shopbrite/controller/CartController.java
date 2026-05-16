package com.shopbrite.controller;
import com.shopbrite.repository.UserRepository;
import com.shopbrite.dto.AddToCartRequest;
import com.shopbrite.dto.CartResponse;
import com.shopbrite.dto.UpdateCartItemRequest;
import com.shopbrite.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    public CartController(CartService cartService,
                          UserRepository userRepository) {
        this.cartService    = cartService;
        this.userRepository = userRepository;
    }

    // GET /api/cart
    // Returns the current user's cart
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    // POST /api/cart/items
    // Add a product to the cart
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddToCartRequest request) {

        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(cartService.addItem(userId, request));
    }

    // PUT /api/cart/items/{cartItemId}
    // Update quantity of a cart item
    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponse> updateItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(
                cartService.updateItem(userId, cartItemId, request));
    }

    // DELETE /api/cart/items/{cartItemId}
    // Remove a single item from the cart
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<Void> removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long cartItemId) {

        Long userId = getUserId(userDetails);
        cartService.removeItem(userId, cartItemId);
        return ResponseEntity.noContent().build();
    }

    // Private helper — gets the user ID from the JWT token
    // @AuthenticationPrincipal gives us the logged in user's details
    // We use the email to look up the actual User ID from the database
    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }
}