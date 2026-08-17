package com.restro.restaurant_management.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MenuCategoryRequest {

    @NotBlank(message = "Category name is required")
    private String name;
}