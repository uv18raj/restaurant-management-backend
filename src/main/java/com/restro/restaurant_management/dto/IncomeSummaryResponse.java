package com.restro.restaurant_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class IncomeSummaryResponse {
    private String period;       // e.g. "2026-08-17", "2026-08", "2026"
    private BigDecimal totalRevenue;
    private long totalOrders;
}