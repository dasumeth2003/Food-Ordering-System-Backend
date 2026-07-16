package com.savoria.food.controller;

import com.savoria.food.dto.CartItemRequest;
import com.savoria.food.dto.CartItemResponse;
import com.savoria.food.dto.CartItemUpdateRequest;
import com.savoria.food.dto.CartResponse;
import com.savoria.food.entity.User;
import com.savoria.food.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Cart Controller — manage the authenticated user's shopping cart.
 * All endpoints require authentication.
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private static final Logger log = LoggerFactory.getLogger(CartController.class);

    private final CartService cartService;

    /** GET /api/cart — Get the current user's cart. */
    @GetMapping
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal User user) {
        log.debug("GET /api/cart — user: {}", user.getEmail());
        return ResponseEntity.ok(cartService.getCart(user));
    }

    /** POST /api/cart/items — Add a food item to the cart. */
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(@AuthenticationPrincipal User user,
                                                @Valid @RequestBody CartItemRequest request) {
        log.info("POST /api/cart/items — user: {}, foodItemId: {}", user.getEmail(), request.getFoodItemId());
        return ResponseEntity.ok(cartService.addItem(user, request));
    }

    /** PUT /api/cart/items/{itemId} — Update quantity of a cart item. */
    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartItemResponse> updateItem(@AuthenticationPrincipal User user,
                                                       @PathVariable Long itemId,
                                                       @Valid @RequestBody CartItemUpdateRequest request) {
        log.info("PUT /api/cart/items/{} — user: {}", itemId, user.getEmail());
        return ResponseEntity.ok(cartService.updateItem(user, itemId, request));
    }

    /** DELETE /api/cart/items/{itemId} — Remove an item from the cart. */
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> removeItem(@AuthenticationPrincipal User user,
                                           @PathVariable Long itemId) {
        log.info("DELETE /api/cart/items/{} — user: {}", itemId, user.getEmail());
        cartService.removeItem(user, itemId);
        return ResponseEntity.noContent().build();
    }

    /** DELETE /api/cart — Clear all items from the cart. */
    @DeleteMapping
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal User user) {
        log.info("DELETE /api/cart — user: {}", user.getEmail());
        cartService.clearCart(user);
        return ResponseEntity.noContent().build();
    }
}
