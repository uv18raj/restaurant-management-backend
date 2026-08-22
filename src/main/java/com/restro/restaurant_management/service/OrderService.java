package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.*;
import com.restro.restaurant_management.entity.*;
import com.restro.restaurant_management.exception.BadRequestException;
import com.restro.restaurant_management.exception.ResourceNotFoundException;
import com.restro.restaurant_management.exception.UnauthorizedException;
import com.restro.restaurant_management.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final PaymentRepository paymentRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        MenuItemRepository menuItemRepository,
                        RestaurantRepository restaurantRepository,
                        RestaurantTableRepository tableRepository,
                        PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        if (!table.getRestaurant().getId().equals(restaurant.getId())) {
            throw new BadRequestException("Invalid table for this restaurant");
        }

        Order order = new Order();
        order.setRestaurant(restaurant);
        order.setTable(table);
        order.setCustomerName(request.getCustomerName());
        order.setCustomerContact(request.getCustomerContact());
        order.setStatus(OrderStatus.PLACED);
        order.setTotalAmount(BigDecimal.ZERO);

        long countSoFar = orderRepository.countByRestaurantId(restaurant.getId());
        order.setOrderNumber((int) countSoFar + 1);

        Order savedOrder = orderRepository.save(order);

        BigDecimal total = BigDecimal.ZERO;
        int maxPrepTime = 0;
        List<OrderItemResponse> itemResponses = new java.util.ArrayList<>();

        for (OrderItemRequest itemReq : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Menu item not found: " + itemReq.getMenuItemId()));

            if (!menuItem.getRestaurant().getId().equals(restaurant.getId())) {
                throw new BadRequestException("Item does not belong to this restaurant: " + menuItem.getName());
            }

            if (!Boolean.TRUE.equals(menuItem.getIsAvailable())) {
                throw new BadRequestException(menuItem.getName() + " is currently unavailable");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPriceAtOrder(menuItem.getPrice());

            orderItemRepository.save(orderItem);

            BigDecimal lineTotal = menuItem.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(lineTotal);

            maxPrepTime = Math.max(maxPrepTime, menuItem.getAvgPrepTimeMin() != null ? menuItem.getAvgPrepTimeMin() : 10);

            itemResponses.add(new OrderItemResponse(
                    menuItem.getId(), menuItem.getName(), itemReq.getQuantity(),
                    menuItem.getPrice(), lineTotal
            ));
        }

        savedOrder.setTotalAmount(total);
        savedOrder.setEstimatedReadyAt(LocalDateTime.now().plusMinutes(maxPrepTime));
        Order finalOrder = orderRepository.save(savedOrder);

        return new OrderResponse(
                finalOrder.getId(), finalOrder.getOrderNumber(), restaurant.getName(),
                finalOrder.getCustomerName(), finalOrder.getCustomerContact(),
                table.getTableNumber(), finalOrder.getStatus(), finalOrder.getTotalAmount(),
                finalOrder.getEstimatedReadyAt(), finalOrder.getCreatedAt(),
                "UNPAID", null, itemResponses
        );
    }

    public OrderResponse getOrderStatus(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return toOrderResponse(order);
    }

    public List<OrderResponse> getRestaurantOrders(Long restaurantId) {
        return orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId)
                .stream()
                .map(this::toOrderResponse)
                .toList();
    }

    public List<OrderResponse> getActiveOrders(Long restaurantId) {
        List<OrderStatus> activeStatuses = List.of(OrderStatus.PLACED, OrderStatus.PREPARING, OrderStatus.READY);
        return orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId)
                .stream()
                .filter(order -> activeStatuses.contains(order.getStatus()))
                .map(this::toOrderResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long restaurantId, Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getRestaurant().getId().equals(restaurantId)) {
            throw new UnauthorizedException("You don't have permission to update this order");
        }

        order.setStatus(newStatus);
        Order updated = orderRepository.save(order);
        return toOrderResponse(updated);
    }

    private OrderResponse toOrderResponse(Order order) {
        List<OrderItemResponse> items = orderItemRepository.findByOrderId(order.getId()).stream()
                .map(oi -> new OrderItemResponse(
                        oi.getMenuItem().getId(), oi.getMenuItem().getName(), oi.getQuantity(),
                        oi.getPriceAtOrder(), oi.getPriceAtOrder().multiply(BigDecimal.valueOf(oi.getQuantity()))
                ))
                .toList();

        String paymentStatus = "UNPAID";
        String paymentMethod = null;
        var paymentOpt = paymentRepository.findByOrderId(order.getId());
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            paymentMethod = payment.getMethod();
            paymentStatus = payment.getStatus() == PaymentStatus.SUCCESS ? "PAID" : "PENDING_CASH";
        }

        return new OrderResponse(
                order.getId(), order.getOrderNumber(), order.getRestaurant().getName(),
                order.getCustomerName(), order.getCustomerContact(),
                order.getTable().getTableNumber(), order.getStatus(), order.getTotalAmount(),
                order.getEstimatedReadyAt(), order.getCreatedAt(),
                paymentStatus, paymentMethod, items
        );
    }
}