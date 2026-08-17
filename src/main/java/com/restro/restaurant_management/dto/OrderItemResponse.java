package com.restro.restaurant_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class OrderItemResponse {
    private Long menuItemId;
    private String itemName;
    private Integer quantity;
    private BigDecimal priceAtOrder;
    private BigDecimal lineTotal;
}