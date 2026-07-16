package com.savoria.food.dto;

import com.savoria.food.enums.FoodStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class FoodItemRequest {
    @NotBlank(message = "Food name is required")
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private Double price;

    private String imageUrl;

    private FoodStatus status = FoodStatus.AVAILABLE;

    @NotNull(message = "Category is required")
    private CategoryRef category;

    @Data
    public static class CategoryRef {
        private Long id;
    }
}
