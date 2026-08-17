package com.restro.restaurant_management.controller;

import com.restro.restaurant_management.dto.MenuItemRequest;
import com.restro.restaurant_management.dto.MenuItemResponse;
import com.restro.restaurant_management.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @PostMapping
    public ResponseEntity<MenuItemResponse> addItem(@Valid @RequestBody MenuItemRequest request,
                                                    Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(menuItemService.addItem(restaurantId, request));
    }

    @GetMapping
    public ResponseEntity<List<MenuItemResponse>> getMyMenu(Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(menuItemService.getMyMenu(restaurantId));
    }

    @PutMapping("/{itemId}")
    public ResponseEntity<MenuItemResponse> updateItem(@PathVariable Long itemId,
                                                       @Valid @RequestBody MenuItemRequest request,
                                                       Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(menuItemService.updateItem(restaurantId, itemId, request));
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long itemId, Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        menuItemService.deleteItem(restaurantId, itemId);
        return ResponseEntity.noContent().build();
    }
}