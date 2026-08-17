package com.restro.restaurant_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MenuCategoryResponse {
    private Long id;
    private String name;
}