package com.restro.restaurant_management.dto;

import com.restro.restaurant_management.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String customerName;
    private String customerContact;
    private String tableNumber;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private LocalDateTime estimatedReadyAt;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;
}