package com.savoria.food.service;

import com.savoria.food.dto.CartItemRequest;
import com.savoria.food.dto.CartItemResponse;
import com.savoria.food.dto.CartItemUpdateRequest;
import com.savoria.food.dto.CartResponse;
import com.savoria.food.entity.*;
import com.savoria.food.enums.FoodStatus;
import com.savoria.food.exception.BadRequestException;
import com.savoria.food.exception.ResourceNotFoundException;
import com.savoria.food.repository.CartItemRepository;
import com.savoria.food.repository.CartRepository;
import com.savoria.food.repository.FoodItemRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * Service for cart operations.
 * Automatically creates a cart for users who don't have one.
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final FoodItemRepository foodItemRepository;
    private final FoodItemService foodItemService;

    /**
     * Get or create cart for a user.
     */
    public CartResponse getCart(User user) {
        Cart cart = getOrCreateCart(user);
        return toResponse(cart);
    }

    /**
     * Add item to cart. If same food already in cart, increase quantity.
     */
    @Transactional
    public CartResponse addItem(User user, CartItemRequest request) {
        log.info("Adding item {} to cart for user {}", request.getFoodItemId(), user.getEmail());

        FoodItem foodItem = foodItemRepository.findById(request.getFoodItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Food item", request.getFoodItemId()));

        if (foodItem.getStatus() == FoodStatus.OUT_OF_STOCK) {
            throw new BadRequestException("Food item is out of stock: " + foodItem.getName());
        }

        Cart cart = getOrCreateCart(user);

        // Check if item already exists in cart
        cartItemRepository.findByCartIdAndFoodItemId(cart.getId(), foodItem.getId())
                .ifPresentOrElse(
                        existingItem -> {
                            existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
                            cartItemRepository.save(existingItem);
                            log.debug("Updated existing cart item quantity");
                        },
                        () -> {
                            CartItem newItem = CartItem.builder()
                                    .cart(cart)
                                    .foodItem(foodItem)
                                    .quantity(request.getQuantity())
                                    .build();
                            cart.getItems().add(cartItemRepository.save(newItem));
                            log.debug("Added new cart item");
                        }
                );

        return toResponse(cartRepository.findById(cart.getId()).orElse(cart));
    }

    /**
     * Update quantity of a specific cart item.
     */
    @Transactional
    public CartItemResponse updateItem(User user, Long itemId, CartItemUpdateRequest request) {
        log.info("Updating cart item {} for user {}", itemId, user.getEmail());

        Cart cart = getOrCreateCart(user);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", itemId));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to your cart");
        }

        item.setQuantity(request.getQuantity());
        return toItemResponse(cartItemRepository.save(item));
    }

    /**
     * Remove a specific item from the cart.
     */
    @Transactional
    public void removeItem(User user, Long itemId) {
        log.info("Removing cart item {} for user {}", itemId, user.getEmail());

        Cart cart = getOrCreateCart(user);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", itemId));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to your cart");
        }

        cartItemRepository.delete(item);
    }

    /**
     * Clear all items from the cart.
     */
    @Transactional
    public void clearCart(User user) {
        log.info("Clearing cart for user {}", user.getEmail());
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    Cart getOrCreateCart(User user) {
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    log.info("Creating new cart for user {}", user.getEmail());
                    Cart newCart = Cart.builder().user(user).build();
                    return cartRepository.save(newCart);
                });
    }

    CartResponse toResponse(Cart cart) {
        return CartResponse.builder()
                .id(cart.getId())
                .items(cart.getItems().stream().map(this::toItemResponse).collect(Collectors.toList()))
                .total(cart.getTotal())
                .build();
    }

    private CartItemResponse toItemResponse(CartItem item) {
        return CartItemResponse.builder()
                .id(item.getId())
                .foodItem(foodItemService.toResponse(item.getFoodItem()))
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }
}
