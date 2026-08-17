package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.MenuItemRequest;
import com.restro.restaurant_management.dto.MenuItemResponse;
import com.restro.restaurant_management.entity.MenuCategory;
import com.restro.restaurant_management.entity.MenuItem;
import com.restro.restaurant_management.entity.Restaurant;
import com.restro.restaurant_management.repository.MenuCategoryRepository;
import com.restro.restaurant_management.repository.MenuItemRepository;
import com.restro.restaurant_management.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final MenuCategoryRepository menuCategoryRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuItemService(MenuItemRepository menuItemRepository,
                           MenuCategoryRepository menuCategoryRepository,
                           RestaurantRepository restaurantRepository) {
        this.menuItemRepository = menuItemRepository;
        this.menuCategoryRepository = menuCategoryRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public MenuItemResponse addItem(Long restaurantId, MenuItemRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        MenuItem item = new MenuItem();
        item.setRestaurant(restaurant);
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setPhotoUrl(request.getPhotoUrl());
        item.setIsAvailable(request.getIsAvailable() != null ? request.getIsAvailable() : true);
        item.setAvgPrepTimeMin(request.getAvgPrepTimeMin() != null ? request.getAvgPrepTimeMin() : 10);

        if (request.getCategoryId() != null) {
            MenuCategory category = menuCategoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            item.setCategory(category);
        }

        MenuItem saved = menuItemRepository.save(item);
        return toResponse(saved);
    }

    public List<MenuItemResponse> getMyMenu(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public MenuItemResponse updateItem(Long restaurantId, Long itemId, MenuItemRequest request) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        // Security check: make sure this item actually belongs to the logged-in restaurant
        if (!item.getRestaurant().getId().equals(restaurantId)) {
            throw new RuntimeException("You don't have permission to edit this item");
        }

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        if (request.getPhotoUrl() != null) item.setPhotoUrl(request.getPhotoUrl());
        if (request.getIsAvailable() != null) item.setIsAvailable(request.getIsAvailable());
        if (request.getAvgPrepTimeMin() != null) item.setAvgPrepTimeMin(request.getAvgPrepTimeMin());

        if (request.getCategoryId() != null) {
            MenuCategory category = menuCategoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            item.setCategory(category);
        }

        MenuItem saved = menuItemRepository.save(item);
        return toResponse(saved);
    }

    public void deleteItem(Long restaurantId, Long itemId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        if (!item.getRestaurant().getId().equals(restaurantId)) {
            throw new RuntimeException("You don't have permission to delete this item");
        }

        menuItemRepository.delete(item);
    }

    private MenuItemResponse toResponse(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getPhotoUrl(),
                item.getCategory() != null ? item.getCategory().getId() : null,
                item.getCategory() != null ? item.getCategory().getName() : null,
                item.getIsAvailable(),
                item.getAvgPrepTimeMin()
        );
    }
}