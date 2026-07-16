package com.savoria.food.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * OrderItem entity - snapshot of food item at time of ordering.
 * Many-to-One with Order and FoodItem.
 */
@Entity
@Table(name = "order_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "food_item_id", nullable = false)
    private FoodItem foodItem;

    @Column(nullable = false)
    private Integer quantity;

    /**
     * Price at the time of ordering (not current price - important for price history).
     */
    @Column(nullable = false)
    private Double price;
}
