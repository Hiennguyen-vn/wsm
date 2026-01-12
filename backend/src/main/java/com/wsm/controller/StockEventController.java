package com.wsm.controller;

import com.wsm.dto.request.CreateStockEventRequest;
import com.wsm.dto.response.ApiResponse;
import com.wsm.dto.response.PageResponse;
import com.wsm.dto.response.StockEventResponse;
import com.wsm.entity.User;
import com.wsm.entity.enums.StockEventStatus;
import com.wsm.entity.enums.StockEventType;
import com.wsm.repository.UserRepository;
import com.wsm.security.SecurityUtils;
import com.wsm.service.StockEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/stock-events")
@RequiredArgsConstructor
@Tag(name = "Stock Events", description = "APIs for stock operations (UC10, UC11)")
public class StockEventController {

    private final StockEventService stockEventService;
    private final SecurityUtils securityUtils;
    private final UserRepository userRepository;

    @PostMapping("/import")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_KEEPER')")
    @Operation(summary = "UC10: Create goods receipt note (Import)")
    public ResponseEntity<ApiResponse<StockEventResponse>> createImport(
            @Valid @RequestBody CreateStockEventRequest request) {
        Long userId = getCurrentUserId();
        StockEventResponse event = stockEventService.createImport(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Import event created successfully", event));
    }

    @PostMapping("/export")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_KEEPER')")
    @Operation(summary = "UC11: Create goods issue note (Export)")
    public ResponseEntity<ApiResponse<StockEventResponse>> createExport(
            @Valid @RequestBody CreateStockEventRequest request) {
        Long userId = getCurrentUserId();
        StockEventResponse event = stockEventService.createExport(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Export event created successfully", event));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_KEEPER')")
    @Operation(summary = "Create general stock event")
    public ResponseEntity<ApiResponse<StockEventResponse>> createStockEvent(
            @Valid @RequestBody CreateStockEventRequest request) {
        Long userId = getCurrentUserId();
        StockEventResponse event = stockEventService.createStockEvent(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Stock event created successfully", event));
    }

    @PostMapping("/{eventId}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_KEEPER')")
    @Operation(summary = "Confirm stock event and update balances")
    public ResponseEntity<ApiResponse<StockEventResponse>> confirmEvent(@PathVariable Long eventId) {
        Long userId = getCurrentUserId();
        StockEventResponse event = stockEventService.confirmEvent(eventId, userId);
        return ResponseEntity.ok(ApiResponse.success("Stock event confirmed successfully", event));
    }

    @PostMapping("/{eventId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE_KEEPER')")
    @Operation(summary = "Cancel stock event")
    public ResponseEntity<ApiResponse<StockEventResponse>> cancelEvent(@PathVariable Long eventId) {
        StockEventResponse event = stockEventService.cancelEvent(eventId);
        return ResponseEntity.ok(ApiResponse.success("Stock event cancelled successfully", event));
    }

    @GetMapping("/{eventId}")
    @Operation(summary = "Get stock event by ID")
    public ResponseEntity<ApiResponse<StockEventResponse>> getEventById(@PathVariable Long eventId) {
        StockEventResponse event = stockEventService.getEventById(eventId);
        return ResponseEntity.ok(ApiResponse.success(event));
    }

    @GetMapping
    @Operation(summary = "Get all stock events with filters")
    public ResponseEntity<ApiResponse<PageResponse<StockEventResponse>>> getEvents(
            @RequestParam(required = false) StockEventType eventType,
            @RequestParam(required = false) StockEventStatus status,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime endDate,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PageResponse<StockEventResponse> events = stockEventService.getEvents(
            eventType, status, warehouseId, startDate, endDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    private Long getCurrentUserId() {
        String keycloakId = securityUtils.getCurrentUserKeycloakId()
            .orElseThrow(() -> new EntityNotFoundException("User not authenticated"));
        
        User user = userRepository.findByKeycloakId(keycloakId)
            .orElseGet(() -> {
                String username = securityUtils.getCurrentUsername()
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));
                return userRepository.findByUsername(username)
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));
            });
        
        return user.getId();
    }
}
