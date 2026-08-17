package com.restro.restaurant_management.controller;

import com.restro.restaurant_management.dto.IncomeSummaryResponse;
import com.restro.restaurant_management.service.IncomeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;

@RestController
@RequestMapping("/api/income")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @GetMapping("/daily")
    public ResponseEntity<IncomeSummaryResponse> getDaily(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(incomeService.getDailyIncome(restaurantId, date));
    }

    @GetMapping("/monthly")
    public ResponseEntity<IncomeSummaryResponse> getMonthly(
            @RequestParam int year, @RequestParam int month,
            Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(incomeService.getMonthlyIncome(restaurantId, YearMonth.of(year, month)));
    }

    @GetMapping("/yearly")
    public ResponseEntity<IncomeSummaryResponse> getYearly(
            @RequestParam int year,
            Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(incomeService.getYearlyIncome(restaurantId, year));
    }

    @GetMapping("/daily/pdf")
    public ResponseEntity<byte[]> getDailyPdf(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        byte[] pdf = incomeService.generateDailyReportPdf(restaurantId, date);
        return buildPdfResponse(pdf, "income-" + date + ".pdf");
    }

    @GetMapping("/monthly/pdf")
    public ResponseEntity<byte[]> getMonthlyPdf(
            @RequestParam int year, @RequestParam int month,
            Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        byte[] pdf = incomeService.generateMonthlyReportPdf(restaurantId, YearMonth.of(year, month));
        return buildPdfResponse(pdf, "income-" + year + "-" + month + ".pdf");
    }

    @GetMapping("/yearly/pdf")
    public ResponseEntity<byte[]> getYearlyPdf(
            @RequestParam int year,
            Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        byte[] pdf = incomeService.generateYearlyReportPdf(restaurantId, year);
        return buildPdfResponse(pdf, "income-" + year + ".pdf");
    }

    private ResponseEntity<byte[]> buildPdfResponse(byte[] pdf, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", filename);
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}