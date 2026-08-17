package com.restro.restaurant_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class QrCodeResponse {
    private Long tableId;
    private String tableNumber;
    private String orderUrl;
    private String qrCodeBase64; // full data URI, ready to use in <img src="...">
}