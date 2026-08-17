package com.restro.restaurant_management.repository;

import com.restro.restaurant_management.entity.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {

    List<MenuCategory> findByRestaurantId(Long restaurantId);
}