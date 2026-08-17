package com.restro.restaurant_management.controller;

import com.restro.restaurant_management.dto.MenuCategoryRequest;
import com.restro.restaurant_management.dto.MenuCategoryResponse;
import com.restro.restaurant_management.service.MenuCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class MenuCategoryController {

    private final MenuCategoryService menuCategoryService;

    public MenuCategoryController(MenuCategoryService menuCategoryService) {
        this.menuCategoryService = menuCategoryService;
    }

    @PostMapping
    public ResponseEntity<MenuCategoryResponse> addCategory(@Valid @RequestBody MenuCategoryRequest request,
                                                            Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(menuCategoryService.addCategory(restaurantId, request));
    }

    @GetMapping
    public ResponseEntity<List<MenuCategoryResponse>> getMyCategories(Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(menuCategoryService.getMyCategories(restaurantId));
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long categoryId, Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        menuCategoryService.deleteCategory(restaurantId, categoryId);
        return ResponseEntity.noContent().build();
    }
}