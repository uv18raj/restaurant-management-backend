package com.restro.restaurant_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class MenuItemResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String photoUrl;
    private Long categoryId;
    private String categoryName;
    private Boolean isAvailable;
    private Integer avgPrepTimeMin;
}