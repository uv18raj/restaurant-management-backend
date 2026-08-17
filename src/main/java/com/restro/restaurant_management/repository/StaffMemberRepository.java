package com.restro.restaurant_management.repository;

import com.restro.restaurant_management.entity.StaffMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StaffMemberRepository extends JpaRepository<StaffMember, Long> {

    Optional<StaffMember> findByEmail(String email);

    boolean existsByEmail(String email);

    List<StaffMember> findByRestaurantId(Long restaurantId);
}