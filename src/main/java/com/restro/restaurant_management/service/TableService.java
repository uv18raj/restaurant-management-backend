package com.restro.restaurant_management.service;

import com.restro.restaurant_management.dto.QrCodeResponse;
import com.restro.restaurant_management.dto.TableRequest;
import com.restro.restaurant_management.dto.TableResponse;
import com.restro.restaurant_management.entity.Restaurant;
import com.restro.restaurant_management.entity.RestaurantTable;
import com.restro.restaurant_management.exception.ResourceNotFoundException;
import com.restro.restaurant_management.exception.UnauthorizedException;
import com.restro.restaurant_management.repository.RestaurantRepository;
import com.restro.restaurant_management.repository.RestaurantTableRepository;
import com.restro.restaurant_management.util.QrCodeGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TableService {

    private final RestaurantTableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;
    private final QrCodeGenerator qrCodeGenerator;

    // Change this to your actual frontend URL later
    private static final String CUSTOMER_APP_BASE_URL = "http://localhost:3000/order";

    public TableService(RestaurantTableRepository tableRepository,
                        RestaurantRepository restaurantRepository,
                        QrCodeGenerator qrCodeGenerator) {
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
        this.qrCodeGenerator = qrCodeGenerator;
    }

    public TableResponse addTable(Long restaurantId, TableRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        RestaurantTable table = new RestaurantTable();
        table.setRestaurant(restaurant);
        table.setTableNumber(request.getTableNumber());

        RestaurantTable saved = tableRepository.save(table);
        return new TableResponse(saved.getId(), saved.getTableNumber());
    }

    public List<TableResponse> getMyTables(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(t -> new TableResponse(t.getId(), t.getTableNumber()))
                .toList();
    }

    public QrCodeResponse getQrCode(Long restaurantId, Long tableId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        if (!table.getRestaurant().getId().equals(restaurantId)) {
            throw new UnauthorizedException("You don't have permission to access this table");
        }

        String orderUrl = CUSTOMER_APP_BASE_URL + "?rid=" + restaurantId + "&tid=" + tableId;
        String qrBase64 = qrCodeGenerator.generateBase64QrCode(orderUrl, 300, 300);

        return new QrCodeResponse(table.getId(), table.getTableNumber(), orderUrl, qrBase64);
    }

    public void deleteTable(Long restaurantId, Long tableId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        if (!table.getRestaurant().getId().equals(restaurantId)) {
            throw new UnauthorizedException("You don't have permission to delete this table");
        }

        tableRepository.delete(table);
    }
}