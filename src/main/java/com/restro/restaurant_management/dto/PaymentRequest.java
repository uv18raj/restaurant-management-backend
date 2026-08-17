package com.restro.restaurant_management.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequest {

    @NotNull(message = "orderId is required")
    private Long orderId;

    // In mock mode this can just be "MOCK" or "CARD"/"UPI" for future real integration
    private String method = "MOCK";
}