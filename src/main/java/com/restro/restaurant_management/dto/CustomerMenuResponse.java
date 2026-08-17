package com.restro.restaurant_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class CustomerMenuResponse {
    private String restaurantName;
    private String tableNumber;
    private List<MenuItemResponse> items;
}