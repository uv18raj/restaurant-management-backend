package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.MenuCategoryRequest;
import com.restro.restaurant_management.dto.MenuCategoryResponse;
import com.restro.restaurant_management.entity.MenuCategory;
import com.restro.restaurant_management.entity.Restaurant;
import com.restro.restaurant_management.exception.ResourceNotFoundException;
import com.restro.restaurant_management.exception.UnauthorizedException;
import com.restro.restaurant_management.repository.MenuCategoryRepository;
import com.restro.restaurant_management.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuCategoryService {

    private final MenuCategoryRepository menuCategoryRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuCategoryService(MenuCategoryRepository menuCategoryRepository,
                               RestaurantRepository restaurantRepository) {
        this.menuCategoryRepository = menuCategoryRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public MenuCategoryResponse addCategory(Long restaurantId, MenuCategoryRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        MenuCategory category = new MenuCategory();
        category.setRestaurant(restaurant);
        category.setName(request.getName());

        MenuCategory saved = menuCategoryRepository.save(category);
        return new MenuCategoryResponse(saved.getId(), saved.getName());
    }

    public List<MenuCategoryResponse> getMyCategories(Long restaurantId) {
        return menuCategoryRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(c -> new MenuCategoryResponse(c.getId(), c.getName()))
                .toList();
    }

    public void deleteCategory(Long restaurantId, Long categoryId) {
        MenuCategory category = menuCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getRestaurant().getId().equals(restaurantId)) {
            throw new UnauthorizedException("You don't have permission to delete this category");
        }

        menuCategoryRepository.delete(category);
    }
}