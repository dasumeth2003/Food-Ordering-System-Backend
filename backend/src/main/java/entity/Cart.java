package com.savoria.food.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Cart entity - One-to-One relationship with User.
 * A user has exactly one cart which holds multiple CartItems.
 */
@Entity
@Table(name = "carts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<CartItem> items = new ArrayList<>();

    /**
     * Calculates total price of all items in the cart.
     */
    @Transient
    public Double getTotal() {
        return items.stream()
                .mapToDouble(i -> i.getFoodItem().getPrice() * i.getQuantity())
                .sum();
    }
}
