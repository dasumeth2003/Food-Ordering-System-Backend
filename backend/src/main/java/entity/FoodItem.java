package com.savoria.food.entity;

import com.savoria.food.enums.FoodStatus;
import jakarta.persistence.*;
import lombok.*;

/**
 * FoodItem entity - belongs to a Category (Many-to-One).
 * Status can be AVAILABLE or OUT_OF_STOCK.
 */
@Entity
@Table(name = "food_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FoodItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private Double price;

    @Column
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private FoodStatus status = FoodStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
}
