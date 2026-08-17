package com.restro.restaurant_management.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StaffLoginRequest {

    @NotBlank
    private String email;

    @NotBlank
    private String password;
}