package com.restro.restaurant_management.repository;

import com.restro.restaurant_management.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);

    @Query("SELECT p FROM Payment p WHERE p.order.restaurant.id = :restaurantId " +
            "AND p.status = 'SUCCESS' AND p.paidAt BETWEEN :start AND :end")
    List<Payment> findSuccessfulPaymentsInRange(@Param("restaurantId") Long restaurantId,
                                                @Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end);
}