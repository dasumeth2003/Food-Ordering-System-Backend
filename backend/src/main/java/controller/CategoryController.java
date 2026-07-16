package com.savoria.food.controller;

import com.savoria.food.dto.CategoryRequest;
import com.savoria.food.dto.CategoryResponse;
import com.savoria.food.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Category Controller — CRUD operations for food categories.
 * GET endpoints are public. POST/PUT/DELETE require ADMIN role.
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);

    private final CategoryService categoryService;

    /** GET /api/categories — List all categories. */
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        log.debug("GET /api/categories");
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    /** GET /api/categories/{id} — Get single category by ID. */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {
        log.debug("GET /api/categories/{}", id);
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    /** POST /api/categories — Create a new category. [ADMIN] */
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        log.info("POST /api/categories — name: {}", request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(request));
    }

    /** PUT /api/categories/{id} — Update an existing category. [ADMIN] */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(@PathVariable Long id,
                                                           @Valid @RequestBody CategoryRequest request) {
        log.info("PUT /api/categories/{}", id);
        return ResponseEntity.ok(categoryService.updateCategory(id, request));
    }

    /** DELETE /api/categories/{id} — Delete a category. [ADMIN] */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        log.info("DELETE /api/categories/{}", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
