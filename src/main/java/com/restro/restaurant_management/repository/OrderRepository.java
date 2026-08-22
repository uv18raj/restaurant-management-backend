package com.restro.restaurant_management.repository;

import com.restro.restaurant_management.entity.Order;
import com.restro.restaurant_management.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByRestaurantId(Long restaurantId);

    List<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status);

    List<Order> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);

    long countByRestaurantId(Long restaurantId);
}