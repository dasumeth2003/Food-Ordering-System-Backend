package com.savoria.food.controller;

import com.savoria.food.dto.FoodItemRequest;
import com.savoria.food.dto.FoodItemResponse;
import com.savoria.food.service.FoodItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Food Controller — CRUD for food items.
 * GET endpoints are public. POST/PUT/DELETE require ADMIN role.
 */
@RestController
@RequestMapping("/api/food")
@RequiredArgsConstructor
public class FoodController {

    private static final Logger log = LoggerFactory.getLogger(FoodController.class);

    private final FoodItemService foodItemService;

    /**
     * GET /api/food — List food items.
     * Optional query params: ?categoryId=1  or  ?search=burger
     */
    @GetMapping
    public ResponseEntity<List<FoodItemResponse>> getAllFoodItems(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search) {
        log.debug("GET /api/food — categoryId={}, search={}", categoryId, search);
        return ResponseEntity.ok(foodItemService.getAllFoodItems(categoryId, search));
    }

    /** GET /api/food/{id} — Get a single food item by ID. */
    @GetMapping("/{id}")
    public ResponseEntity<FoodItemResponse> getFoodItemById(@PathVariable Long id) {
        log.debug("GET /api/food/{}", id);
        return ResponseEntity.ok(foodItemService.getFoodItemById(id));
    }

    /** POST /api/food — Create a new food item. [ADMIN] */
    @PostMapping
    public ResponseEntity<FoodItemResponse> createFoodItem(@Valid @RequestBody FoodItemRequest request) {
        log.info("POST /api/food — name: {}", request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(foodItemService.createFoodItem(request));
    }

    /** PUT /api/food/{id} — Update a food item. [ADMIN] */
    @PutMapping("/{id}")
    public ResponseEntity<FoodItemResponse> updateFoodItem(@PathVariable Long id,
                                                           @Valid @RequestBody FoodItemRequest request) {
        log.info("PUT /api/food/{}", id);
        return ResponseEntity.ok(foodItemService.updateFoodItem(id, request));
    }

    /** DELETE /api/food/{id} — Delete a food item. [ADMIN] */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFoodItem(@PathVariable Long id) {
        log.info("DELETE /api/food/{}", id);
        foodItemService.deleteFoodItem(id);
        return ResponseEntity.noContent().build();
    }
}
