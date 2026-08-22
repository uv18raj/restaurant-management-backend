package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.PaymentRequest;
import com.restro.restaurant_management.dto.PaymentResponse;
import com.restro.restaurant_management.entity.*;
import com.restro.restaurant_management.exception.BadRequestException;
import com.restro.restaurant_management.exception.ResourceNotFoundException;
import com.restro.restaurant_management.exception.UnauthorizedException;
import com.restro.restaurant_management.repository.*;
import com.restro.restaurant_management.util.PdfReceiptGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PdfReceiptGenerator pdfReceiptGenerator;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository,
                          OrderItemRepository orderItemRepository,
                          PdfReceiptGenerator pdfReceiptGenerator) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.pdfReceiptGenerator = pdfReceiptGenerator;
    }

    @Transactional
    public PaymentResponse makePayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (paymentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new BadRequestException("A payment already exists for this order");
        }

        String method = request.getMethod() != null ? request.getMethod().toUpperCase() : "MOCK";
        boolean isCash = "CASH".equals(method);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setMethod(method);
        // Cash payments start PENDING until staff confirms they physically collected it.
        // Online/mock payments succeed immediately.
        payment.setStatus(isCash ? PaymentStatus.PENDING : PaymentStatus.SUCCESS);
        payment.setTransactionRef(isCash ? "CASH-AT-COUNTER" : "MOCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        payment.setPaidAt(isCash ? null : LocalDateTime.now());

        Payment saved = paymentRepository.save(payment);

        return new PaymentResponse(
                saved.getId(), order.getId(), saved.getAmount(),
                saved.getStatus(), saved.getTransactionRef(), saved.getPaidAt()
        );
    }

    @Transactional
    public PaymentResponse markCashCollected(Long restaurantId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getRestaurant().getId().equals(restaurantId)) {
            throw new UnauthorizedException("You don't have permission to update this order's payment");
        }

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BadRequestException("No pending cash payment found for this order"));

        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());
        Payment saved = paymentRepository.save(payment);

        return new PaymentResponse(
                saved.getId(), order.getId(), saved.getAmount(),
                saved.getStatus(), saved.getTransactionRef(), saved.getPaidAt()
        );
    }

    public byte[] generateReceiptPdf(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BadRequestException("This order has not been paid for yet"));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new BadRequestException("Payment for this order is still pending");
        }

        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);

        List<PdfReceiptGenerator.ReceiptLine> lines = orderItems.stream()
                .map(oi -> new PdfReceiptGenerator.ReceiptLine(
                        oi.getMenuItem().getName(),
                        oi.getQuantity(),
                        oi.getPriceAtOrder(),
                        oi.getPriceAtOrder().multiply(java.math.BigDecimal.valueOf(oi.getQuantity()))
                ))
                .toList();

        String paidAtFormatted = payment.getPaidAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

        return pdfReceiptGenerator.generateReceipt(
                order.getRestaurant().getName(),
                order.getId(),
                order.getCustomerName(),
                order.getTable().getTableNumber(),
                lines,
                order.getTotalAmount(),
                paidAtFormatted
        );
    }
}