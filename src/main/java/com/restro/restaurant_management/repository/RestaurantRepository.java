package com.restro.restaurant_management.repository;

import com.restro.restaurant_management.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    Optional<Restaurant> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Restaurant> findByResetToken(String resetToken);
}