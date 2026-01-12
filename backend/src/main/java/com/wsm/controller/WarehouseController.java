package com.wsm.controller;

import com.wsm.dto.response.ApiResponse;
import com.wsm.service.WarehouseService;
import com.wsm.service.WarehouseService.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/warehouses")
@RequiredArgsConstructor
@Tag(name = "Warehouse Management", description = "APIs for warehouse management")
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new warehouse")
    public ResponseEntity<ApiResponse<WarehouseResponse>> createWarehouse(
            @Valid @RequestBody CreateWarehouseRequest request) {
        WarehouseResponse warehouse = warehouseService.createWarehouse(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Warehouse created successfully", warehouse));
    }

    @PutMapping("/{warehouseId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update warehouse")
    public ResponseEntity<ApiResponse<WarehouseResponse>> updateWarehouse(
            @PathVariable Long warehouseId,
            @Valid @RequestBody UpdateWarehouseRequest request) {
        WarehouseResponse warehouse = warehouseService.updateWarehouse(warehouseId, request);
        return ResponseEntity.ok(ApiResponse.success("Warehouse updated successfully", warehouse));
    }

    @GetMapping("/{warehouseId}")
    @Operation(summary = "Get warehouse by ID")
    public ResponseEntity<ApiResponse<WarehouseResponse>> getWarehouseById(@PathVariable Long warehouseId) {
        WarehouseResponse warehouse = warehouseService.getWarehouseById(warehouseId);
        return ResponseEntity.ok(ApiResponse.success(warehouse));
    }

    @GetMapping
    @Operation(summary = "Get all warehouses with pagination")
    public ResponseEntity<ApiResponse<Page<WarehouseResponse>>> getAllWarehouses(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<WarehouseResponse> warehouses = warehouseService.getAllWarehouses(pageable);
        return ResponseEntity.ok(ApiResponse.success(warehouses));
    }

    @GetMapping("/list")
    @Operation(summary = "Get all active warehouses (for dropdown)")
    public ResponseEntity<ApiResponse<List<WarehouseResponse>>> getAllActiveWarehouses() {
        List<WarehouseResponse> warehouses = warehouseService.getAllActiveWarehouses();
        return ResponseEntity.ok(ApiResponse.success(warehouses));
    }

    @DeleteMapping("/{warehouseId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete warehouse (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deleteWarehouse(@PathVariable Long warehouseId) {
        warehouseService.deleteWarehouse(warehouseId);
        return ResponseEntity.ok(ApiResponse.success("Warehouse deleted successfully"));
    }
}
