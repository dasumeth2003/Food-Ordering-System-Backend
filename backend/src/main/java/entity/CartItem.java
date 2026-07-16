package com.savoria.food.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * CartItem entity - Many-to-One with Cart and FoodItem.
 * Tracks quantity of each food item in a cart.
 */
@Entity
@Table(name = "cart_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "food_item_id", nullable = false)
    private FoodItem foodItem;

    @Column(nullable = false)
    private Integer quantity;

    /**
     * Calculates subtotal for this line item.
     */
    @Transient
    public Double getSubtotal() {
        return foodItem.getPrice() * quantity;
    }
}
