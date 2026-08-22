package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.AuthResponse;
import com.restro.restaurant_management.dto.LoginRequest;
import com.restro.restaurant_management.dto.SignupRequest;
import com.restro.restaurant_management.entity.Restaurant;
import com.restro.restaurant_management.exception.BadRequestException;
import com.restro.restaurant_management.exception.ResourceNotFoundException;
import com.restro.restaurant_management.exception.UnauthorizedException;
import com.restro.restaurant_management.repository.RestaurantRepository;
import com.restro.restaurant_management.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             PasswordEncoder passwordEncoder,
                             JwtUtil jwtUtil) {
        this.restaurantRepository = restaurantRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse signup(SignupRequest request) {
        if (restaurantRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setEmail(request.getEmail());
        restaurant.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        restaurant.setAddress(request.getAddress());

        Restaurant saved = restaurantRepository.save(restaurant);

        String token = jwtUtil.generateToken(saved.getId(), saved.getEmail(), "OWNER");

        return new AuthResponse(token, saved.getId(), saved.getName(), saved.getEmail(), "OWNER");
    }

    public AuthResponse login(LoginRequest request) {
        Restaurant restaurant = restaurantRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), restaurant.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(restaurant.getId(), restaurant.getEmail(), "OWNER");

        return new AuthResponse(token, restaurant.getId(), restaurant.getName(), restaurant.getEmail(), "OWNER");
    }

    public String forgotPassword(String email) {
        Restaurant restaurant = restaurantRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No account found with this email"));

        String token = UUID.randomUUID().toString();
        restaurant.setResetToken(token);
        restaurant.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
        restaurantRepository.save(restaurant);

        // NOTE: No email service is configured yet. The token is returned directly in the
        // API response for now (dev-mode). In production this would be emailed instead.
        return token;
    }

    public void resetPassword(String token, String newPassword) {
        Restaurant restaurant = restaurantRepository.findByResetToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset token"));

        if (restaurant.getResetTokenExpiry() == null || restaurant.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Invalid or expired reset token");
        }

        restaurant.setPasswordHash(passwordEncoder.encode(newPassword));
        restaurant.setResetToken(null);
        restaurant.setResetTokenExpiry(null);
        restaurantRepository.save(restaurant);
    }
}