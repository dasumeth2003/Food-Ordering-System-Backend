package com.savoria.food.repository;

import com.savoria.food.entity.FoodItem;
import com.savoria.food.enums.FoodStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    List<FoodItem> findByCategoryId(Long categoryId);
    List<FoodItem> findByStatus(FoodStatus status);
    List<FoodItem> findByNameContainingIgnoreCase(String name);
    List<FoodItem> findByCategoryIdAndStatus(Long categoryId, FoodStatus status);
}
