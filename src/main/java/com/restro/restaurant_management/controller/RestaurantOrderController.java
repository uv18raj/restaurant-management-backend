package com.restro.restaurant_management.controller;

import com.restro.restaurant_management.dto.OrderResponse;
import com.restro.restaurant_management.dto.PaymentResponse;
import com.restro.restaurant_management.dto.UpdateOrderStatusRequest;
import com.restro.restaurant_management.service.OrderService;
import com.restro.restaurant_management.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class RestaurantOrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;

    public RestaurantOrderController(OrderService orderService, PaymentService paymentService) {
        this.orderService = orderService;
        this.paymentService = paymentService;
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

    @PatchMapping("/{orderId}/mark-cash-paid")
    public ResponseEntity<PaymentResponse> markCashPaid(@PathVariable Long orderId, Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(paymentService.markCashCollected(restaurantId, orderId));
    }
}