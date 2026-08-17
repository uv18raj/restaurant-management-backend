package com.restro.restaurant_management.controller;

import com.restro.restaurant_management.dto.QrCodeResponse;
import com.restro.restaurant_management.dto.TableRequest;
import com.restro.restaurant_management.dto.TableResponse;
import com.restro.restaurant_management.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    @PostMapping
    public ResponseEntity<TableResponse> addTable(@Valid @RequestBody TableRequest request,
                                                  Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(tableService.addTable(restaurantId, request));
    }

    @GetMapping
    public ResponseEntity<List<TableResponse>> getMyTables(Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(tableService.getMyTables(restaurantId));
    }

    @GetMapping("/{tableId}/qrcode")
    public ResponseEntity<QrCodeResponse> getQrCode(@PathVariable Long tableId,
                                                    Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(tableService.getQrCode(restaurantId, tableId));
    }

    @DeleteMapping("/{tableId}")
    public ResponseEntity<Void> deleteTable(@PathVariable Long tableId, Authentication authentication) {
        Long restaurantId = (Long) authentication.getPrincipal();
        tableService.deleteTable(restaurantId, tableId);
        return ResponseEntity.noContent().build();
    }
}