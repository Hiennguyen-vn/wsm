package com.wsm.controller;

import com.wsm.dto.response.ApiResponse;
import com.wsm.dto.response.LowStockAlertResponse;
import com.wsm.dto.response.PageResponse;
import com.wsm.dto.response.StockBalanceResponse;
import com.wsm.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "APIs for inventory management (UC12, UC13, UC14)")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/stock")
    @Operation(summary = "UC12: View stock in real time")
    public ResponseEntity<ApiResponse<PageResponse<StockBalanceResponse>>> getStockBalance(
            @RequestParam(required = false) Long warehouseId,
            @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PageResponse<StockBalanceResponse> stock = inventoryService.getStockBalance(warehouseId, pageable);
        return ResponseEntity.ok(ApiResponse.success(stock));
    }

    @GetMapping("/alerts")
    @Operation(summary = "UC13: Get low stock alerts")
    public ResponseEntity<ApiResponse<List<LowStockAlertResponse>>> getLowStockAlerts(
            @RequestParam(required = false) Long warehouseId) {
        List<LowStockAlertResponse> alerts;
        
        if (warehouseId != null) {
            alerts = inventoryService.getLowStockAlertsByWarehouse(warehouseId);
        } else {
            alerts = inventoryService.getLowStockAlerts();
        }
        
        return ResponseEntity.ok(ApiResponse.success(alerts));
    }

    @GetMapping("/history")
    @Operation(summary = "UC14: View product transaction history")
    public ResponseEntity<ApiResponse<PageResponse<InventoryService.TransactionHistoryResponse>>> getTransactionHistory(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime endDate,
            @PageableDefault(size = 20, sort = "postedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PageResponse<InventoryService.TransactionHistoryResponse> history = inventoryService.getTransactionHistory(
            productId, warehouseId, startDate, endDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(history));
    }
}
