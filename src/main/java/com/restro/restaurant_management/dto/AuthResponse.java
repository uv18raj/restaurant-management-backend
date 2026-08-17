package com.restro.restaurant_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Long restaurantId;
    private String name;
    private String email;
    private String role;
}