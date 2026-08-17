package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.IncomeSummaryResponse;
import com.restro.restaurant_management.entity.Payment;
import com.restro.restaurant_management.repository.PaymentRepository;
import com.restro.restaurant_management.repository.RestaurantRepository;
import com.restro.restaurant_management.util.PdfReportGenerator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class IncomeService {

    private final PaymentRepository paymentRepository;
    private final RestaurantRepository restaurantRepository;
    private final PdfReportGenerator pdfReportGenerator;

    public IncomeService(PaymentRepository paymentRepository,
                         RestaurantRepository restaurantRepository,
                         PdfReportGenerator pdfReportGenerator) {
        this.paymentRepository = paymentRepository;
        this.restaurantRepository = restaurantRepository;
        this.pdfReportGenerator = pdfReportGenerator;
    }

    public IncomeSummaryResponse getDailyIncome(Long restaurantId, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        List<Payment> payments = paymentRepository.findSuccessfulPaymentsInRange(restaurantId, start, end);
        return buildSummary(date.toString(), payments);
    }

    public IncomeSummaryResponse getMonthlyIncome(Long restaurantId, YearMonth yearMonth) {
        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.atEndOfMonth().atTime(23, 59, 59);
        List<Payment> payments = paymentRepository.findSuccessfulPaymentsInRange(restaurantId, start, end);
        return buildSummary(yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM")), payments);
    }

    public IncomeSummaryResponse getYearlyIncome(Long restaurantId, int year) {
        LocalDateTime start = LocalDate.of(year, 1, 1).atStartOfDay();
        LocalDateTime end = LocalDate.of(year, 12, 31).atTime(23, 59, 59);
        List<Payment> payments = paymentRepository.findSuccessfulPaymentsInRange(restaurantId, start, end);
        return buildSummary(String.valueOf(year), payments);
    }

    private IncomeSummaryResponse buildSummary(String period, List<Payment> payments) {
        BigDecimal total = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new IncomeSummaryResponse(period, total, payments.size());
    }

    public byte[] generateDailyReportPdf(Long restaurantId, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        return buildReportPdf(restaurantId, date.toString(), start, end);
    }

    public byte[] generateMonthlyReportPdf(Long restaurantId, YearMonth yearMonth) {
        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.atEndOfMonth().atTime(23, 59, 59);
        return buildReportPdf(restaurantId, yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM")), start, end);
    }

    public byte[] generateYearlyReportPdf(Long restaurantId, int year) {
        LocalDateTime start = LocalDate.of(year, 1, 1).atStartOfDay();
        LocalDateTime end = LocalDate.of(year, 12, 31).atTime(23, 59, 59);
        return buildReportPdf(restaurantId, String.valueOf(year), start, end);
    }

    private byte[] buildReportPdf(Long restaurantId, String period, LocalDateTime start, LocalDateTime end) {
        String restaurantName = restaurantRepository.findById(restaurantId)
                .map(r -> r.getName())
                .orElse("Restaurant");

        List<Payment> payments = paymentRepository.findSuccessfulPaymentsInRange(restaurantId, start, end);

        List<PdfReportGenerator.PaymentRow> rows = payments.stream()
                .map(p -> new PdfReportGenerator.PaymentRow(
                        p.getOrder().getId(),
                        p.getOrder().getCustomerName(),
                        p.getOrder().getTable().getTableNumber(),
                        p.getAmount(),
                        p.getPaidAt()
                ))
                .toList();

        BigDecimal total = payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return pdfReportGenerator.generateIncomeReport(restaurantName, period, rows, total);
    }
}