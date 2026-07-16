package com.savoria.food.service;

import com.savoria.food.dto.CategoryResponse;
import com.savoria.food.dto.FoodItemRequest;
import com.savoria.food.dto.FoodItemResponse;
import com.savoria.food.entity.Category;
import com.savoria.food.entity.FoodItem;
import com.savoria.food.exception.ResourceNotFoundException;
import com.savoria.food.repository.CategoryRepository;
import com.savoria.food.repository.FoodItemRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing food items.
 * Supports filtering by category and search by name.
 */
@Service
@RequiredArgsConstructor
public class FoodItemService {

    private static final Logger log = LoggerFactory.getLogger(FoodItemService.class);

    private final FoodItemRepository foodItemRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public List<FoodItemResponse> getAllFoodItems(Long categoryId, String search) {
        log.debug("Fetching food items - categoryId: {}, search: {}", categoryId, search);

        List<FoodItem> items;
        if (categoryId != null) {
            items = foodItemRepository.findByCategoryId(categoryId);
        } else if (search != null && !search.isBlank()) {
            items = foodItemRepository.findByNameContainingIgnoreCase(search);
        } else {
            items = foodItemRepository.findAll();
        }

        return items.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public FoodItemResponse getFoodItemById(Long id) {
        return toResponse(findById(id));
    }

    public FoodItemResponse createFoodItem(FoodItemRequest request) {
        log.info("Creating food item: {}", request.getName());
        Category category = findCategory(request.getCategory().getId());

        FoodItem item = FoodItem.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .imageUrl(request.getImageUrl())
                .status(request.getStatus())
                .category(category)
                .build();

        return toResponse(foodItemRepository.save(item));
    }

    public FoodItemResponse updateFoodItem(Long id, FoodItemRequest request) {
        log.info("Updating food item id: {}", id);
        FoodItem item = findById(id);
        Category category = findCategory(request.getCategory().getId());

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImageUrl(request.getImageUrl());
        item.setStatus(request.getStatus());
        item.setCategory(category);

        return toResponse(foodItemRepository.save(item));
    }

    public void deleteFoodItem(Long id) {
        log.info("Deleting food item id: {}", id);
        FoodItem item = findById(id);
        foodItemRepository.delete(item);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private FoodItem findById(Long id) {
        return foodItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food item", id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    public FoodItemResponse toResponse(FoodItem item) {
        return FoodItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .imageUrl(item.getImageUrl())
                .status(item.getStatus())
                .category(categoryService.toResponse(item.getCategory()))
                .build();
    }
}
