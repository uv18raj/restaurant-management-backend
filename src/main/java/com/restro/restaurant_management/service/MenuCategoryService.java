package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.MenuCategoryRequest;
import com.restro.restaurant_management.dto.MenuCategoryResponse;
import com.restro.restaurant_management.entity.MenuCategory;
import com.restro.restaurant_management.entity.MenuItem;
import com.restro.restaurant_management.entity.Restaurant;
import com.restro.restaurant_management.exception.ResourceNotFoundException;
import com.restro.restaurant_management.exception.UnauthorizedException;
import com.restro.restaurant_management.repository.MenuCategoryRepository;
import com.restro.restaurant_management.repository.MenuItemRepository;
import com.restro.restaurant_management.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuCategoryService {

    private final MenuCategoryRepository menuCategoryRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public MenuCategoryService(MenuCategoryRepository menuCategoryRepository,
                               RestaurantRepository restaurantRepository,
                               MenuItemRepository menuItemRepository) {
        this.menuCategoryRepository = menuCategoryRepository;
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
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

        // Detach any menu items pointing to this category first, so deleting it
        // doesn't fail on the foreign key, and items simply become "Uncategorized".
        List<MenuItem> items = menuItemRepository.findByCategoryId(categoryId);
        for (MenuItem item : items) {
            item.setCategory(null);
        }
        menuItemRepository.saveAll(items);

        menuCategoryRepository.delete(category);
    }
}