package com.restro.restaurant_management.controller;

import com.restro.restaurant_management.dto.AuthResponse;
import com.restro.restaurant_management.dto.LoginRequest;
import com.restro.restaurant_management.dto.SignupRequest;
import com.restro.restaurant_management.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RestaurantService restaurantService;

    public AuthController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.ok(restaurantService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(restaurantService.login(request));
    }
}