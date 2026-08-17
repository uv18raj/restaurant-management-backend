package com.restro.restaurant_management.controller;

import com.restro.restaurant_management.dto.CustomerMenuResponse;
import com.restro.restaurant_management.service.CustomerMenuService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer")
public class CustomerMenuController {

    private final CustomerMenuService customerMenuService;

    public CustomerMenuController(CustomerMenuService customerMenuService) {
        this.customerMenuService = customerMenuService;
    }

    @GetMapping("/menu")
    public ResponseEntity<CustomerMenuResponse> getMenu(@RequestParam Long rid, @RequestParam Long tid) {
        return ResponseEntity.ok(customerMenuService.getMenu(rid, tid));
    }
}