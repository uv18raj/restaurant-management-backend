package com.restro.restaurant_management.controller;

import com.restro.restaurant_management.dto.AuthResponse;
import com.restro.restaurant_management.dto.StaffLoginRequest;
import com.restro.restaurant_management.dto.StaffMemberResponse;
import com.restro.restaurant_management.dto.StaffSignupRequest;
import com.restro.restaurant_management.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @PostMapping
    public ResponseEntity<StaffMemberResponse> addStaff(@Valid @RequestBody StaffSignupRequest request,
                                                        Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(staffService.addStaff(restaurantId, request));
    }

    @GetMapping
    public ResponseEntity<List<StaffMemberResponse>> getMyStaff(Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(staffService.getMyStaff(restaurantId));
    }

    @DeleteMapping("/{staffId}")
    public ResponseEntity<Void> deleteStaff(@PathVariable Long staffId, Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        staffService.deleteStaff(restaurantId, staffId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody StaffLoginRequest request) {
        return ResponseEntity.ok(staffService.login(request));
    }
}