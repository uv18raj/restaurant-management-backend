package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.CustomerMenuResponse;
import com.restro.restaurant_management.dto.MenuItemResponse;
import com.restro.restaurant_management.entity.MenuItem;
import com.restro.restaurant_management.entity.Restaurant;
import com.restro.restaurant_management.entity.RestaurantTable;
import com.restro.restaurant_management.exception.ResourceNotFoundException;
import com.restro.restaurant_management.repository.MenuItemRepository;
import com.restro.restaurant_management.repository.RestaurantRepository;
import com.restro.restaurant_management.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerMenuService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final MenuItemRepository menuItemRepository;

    public CustomerMenuService(RestaurantRepository restaurantRepository,
                               RestaurantTableRepository tableRepository,
                               MenuItemRepository menuItemRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public CustomerMenuResponse getMenu(Long restaurantId, Long tableId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        // Safety check: make sure this table actually belongs to this restaurant
        if (!table.getRestaurant().getId().equals(restaurantId)) {
            throw new ResourceNotFoundException("Invalid table for this restaurant");
        }

        var items = menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId)
                .stream()
                .map(this::toResponse)
                .toList();

        return new CustomerMenuResponse(restaurant.getName(), table.getTableNumber(), items);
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