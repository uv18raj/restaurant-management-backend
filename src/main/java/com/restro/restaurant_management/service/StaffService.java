package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.AuthResponse;
import com.restro.restaurant_management.dto.StaffLoginRequest;
import com.restro.restaurant_management.dto.StaffMemberResponse;
import com.restro.restaurant_management.dto.StaffSignupRequest;
import com.restro.restaurant_management.entity.Restaurant;
import com.restro.restaurant_management.entity.StaffMember;
import com.restro.restaurant_management.exception.BadRequestException;
import com.restro.restaurant_management.exception.ResourceNotFoundException;
import com.restro.restaurant_management.exception.UnauthorizedException;
import com.restro.restaurant_management.repository.RestaurantRepository;
import com.restro.restaurant_management.repository.StaffMemberRepository;
import com.restro.restaurant_management.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StaffService {

    private final StaffMemberRepository staffMemberRepository;
    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public StaffService(StaffMemberRepository staffMemberRepository,
                        RestaurantRepository restaurantRepository,
                        PasswordEncoder passwordEncoder,
                        JwtUtil jwtUtil) {
        this.staffMemberRepository = staffMemberRepository;
        this.restaurantRepository = restaurantRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public StaffMemberResponse addStaff(Long restaurantId, StaffSignupRequest request) {
        if (staffMemberRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use");
        }

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        StaffMember staff = new StaffMember();
        staff.setRestaurant(restaurant);
        staff.setName(request.getName());
        staff.setEmail(request.getEmail());
        staff.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        StaffMember saved = staffMemberRepository.save(staff);
        return new StaffMemberResponse(saved.getId(), saved.getName(), saved.getEmail());
    }

    public List<StaffMemberResponse> getMyStaff(Long restaurantId) {
        return staffMemberRepository.findByRestaurantId(restaurantId).stream()
                .map(s -> new StaffMemberResponse(s.getId(), s.getName(), s.getEmail()))
                .toList();
    }

    public void deleteStaff(Long restaurantId, Long staffId) {
        StaffMember staff = staffMemberRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found"));

        if (!staff.getRestaurant().getId().equals(restaurantId)) {
            throw new UnauthorizedException("You don't have permission to remove this staff member");
        }

        staffMemberRepository.delete(staff);
    }

    public AuthResponse login(StaffLoginRequest request) {
        StaffMember staff = staffMemberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), staff.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        Long restaurantId = staff.getRestaurant().getId();
        String token = jwtUtil.generateToken(restaurantId, staff.getEmail(), "STAFF");

        return new AuthResponse(token, restaurantId, staff.getName(), staff.getEmail(), "STAFF");
    }
}