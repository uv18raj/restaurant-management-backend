package com.restro.restaurant_management.controller;

import com.restro.restaurant_management.dto.OrderResponse;
import com.restro.restaurant_management.dto.UpdateOrderStatusRequest;
import com.restro.restaurant_management.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class RestaurantOrderController {

    private final OrderService orderService;

    public RestaurantOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(orderService.getRestaurantOrders(restaurantId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<OrderResponse>> getActiveOrders(Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(orderService.getActiveOrders(restaurantId));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long orderId,
                                                      @Valid @RequestBody UpdateOrderStatusRequest request,
                                                      Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(orderService.updateOrderStatus(restaurantId, orderId, request.getStatus()));
    }
}