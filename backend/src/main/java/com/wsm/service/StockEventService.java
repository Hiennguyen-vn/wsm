package com.wsm.service;

import com.wsm.dto.request.CreateStockEventRequest;
import com.wsm.dto.request.StockEventItemRequest;
import com.wsm.dto.response.PageResponse;
import com.wsm.dto.response.StockEventResponse;
import com.wsm.entity.*;
import com.wsm.entity.enums.StockEventStatus;
import com.wsm.entity.enums.StockEventType;
import com.wsm.exception.BusinessException;
import com.wsm.exception.InsufficientStockException;
import com.wsm.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockEventService {

    private final StockEventRepository stockEventRepository;
    private final StockBalanceRepository stockBalanceRepository;
    private final InventoryLedgerRepository inventoryLedgerRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final PartnerRepository partnerRepository;
    private final UserRepository userRepository;

    // UC10: Create Goods Receipt Note (Import)
    @Transactional
    public StockEventResponse createImport(CreateStockEventRequest request, Long userId) {
        log.info("Creating import event");

        request.setEventType(StockEventType.IMPORT);
        validateImportRequest(request);

        return createStockEvent(request, userId);
    }

    // UC11: Create Goods Issue Note (Export)
    @Transactional
    public StockEventResponse createExport(CreateStockEventRequest request, Long userId) {
        log.info("Creating export event");

        request.setEventType(StockEventType.EXPORT);
        validateExportRequest(request);

        // Validate stock availability
        Warehouse fromWarehouse = warehouseRepository.findById(request.getFromWarehouseId())
            .orElseThrow(() -> new EntityNotFoundException("Warehouse not found"));

        for (StockEventItemRequest item : request.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + item.getProductId()));

            StockBalance balance = stockBalanceRepository
                .findByWarehouseIdAndProductId(request.getFromWarehouseId(), item.getProductId())
                .orElse(null);

            if (balance == null || !balance.hasSufficientStock(item.getQuantity())) {
                throw new InsufficientStockException(product.getName(), fromWarehouse.getName());
            }
        }

        return createStockEvent(request, userId);
    }

    // Create general stock event
    @Transactional
    public StockEventResponse createStockEvent(CreateStockEventRequest request, Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        // Generate reference code
        String referenceCode = generateReferenceCode(request.getEventType());

        // Create stock event
        StockEvent event = StockEvent.builder()
            .referenceCode(referenceCode)
            .eventType(request.getEventType())
            .description(request.getDescription())
            .createdBy(user)
            .build();

        // Set warehouses
        if (request.getFromWarehouseId() != null) {
            Warehouse fromWarehouse = warehouseRepository.findById(request.getFromWarehouseId())
                .orElseThrow(() -> new EntityNotFoundException("From warehouse not found"));
            event.setFromWarehouse(fromWarehouse);
        }
        if (request.getToWarehouseId() != null) {
            Warehouse toWarehouse = warehouseRepository.findById(request.getToWarehouseId())
                .orElseThrow(() -> new EntityNotFoundException("To warehouse not found"));
            event.setToWarehouse(toWarehouse);
        }

        // Set partners
        if (request.getFromPartnerId() != null) {
            Partner fromPartner = partnerRepository.findById(request.getFromPartnerId())
                .orElseThrow(() -> new EntityNotFoundException("From partner not found"));
            event.setFromPartner(fromPartner);
        }
        if (request.getToPartnerId() != null) {
            Partner toPartner = partnerRepository.findById(request.getToPartnerId())
                .orElseThrow(() -> new EntityNotFoundException("To partner not found"));
            event.setToPartner(toPartner);
        }

        // Add items
        int lineNo = 1;
        for (StockEventItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + itemRequest.getProductId()));

            StockEventItem item = StockEventItem.builder()
                .lineNo(lineNo++)
                .product(product)
                .quantity(itemRequest.getQuantity())
                .unitPrice(itemRequest.getUnitPrice())
                .locationId(itemRequest.getLocationId())
                .lotNumber(itemRequest.getLotNumber())
                .serialNumber(itemRequest.getSerialNumber())
                .build();

            event.addItem(item);
        }

        event = stockEventRepository.save(event);
        log.info("Stock event created: {} - {}", event.getReferenceCode(), event.getEventType());

        return StockEventResponse.fromEntity(event);
    }

    // Confirm stock event and update balances
    @Transactional
    public StockEventResponse confirmEvent(Long eventId, Long userId) {
        log.info("Confirming stock event: {}", eventId);

        StockEvent event = stockEventRepository.findById(eventId)
            .orElseThrow(() -> new EntityNotFoundException("Stock event not found: " + eventId));

        if (!event.isPending()) {
            throw new BusinessException("Can only confirm PENDING events");
        }

        User confirmer = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        // Process based on event type
        switch (event.getEventType()) {
            case IMPORT -> processImport(event, confirmer);
            case EXPORT -> processExport(event, confirmer);
            case TRANSFER -> processTransfer(event, confirmer);
            case ADJUSTMENT -> processAdjustment(event, confirmer);
            case RETURN -> processReturn(event, confirmer);
        }

        event.confirm(confirmer);
        event = stockEventRepository.save(event);

        log.info("Stock event confirmed: {}", eventId);
        return StockEventResponse.fromEntity(event);
    }

    private void processImport(StockEvent event, User user) {
        for (StockEventItem item : event.getItems()) {
            // Update stock balance
            StockBalance balance = stockBalanceRepository
                .findByWarehouseIdAndProductIdForUpdate(event.getToWarehouse().getId(), item.getProduct().getId())
                .orElseGet(() -> StockBalance.builder()
                    .warehouse(event.getToWarehouse())
                    .product(item.getProduct())
                    .build());

            balance.setCurrentQty(balance.getCurrentQty().add(item.getQuantity()));
            stockBalanceRepository.save(balance);

            // Create ledger entry
            createLedgerEntry(event, item, event.getToWarehouse(), item.getQuantity(), BigDecimal.ZERO, user);
        }
    }

    private void processExport(StockEvent event, User user) {
        for (StockEventItem item : event.getItems()) {
            // Update stock balance with lock
            StockBalance balance = stockBalanceRepository
                .findByWarehouseIdAndProductIdForUpdate(event.getFromWarehouse().getId(), item.getProduct().getId())
                .orElseThrow(() -> new BusinessException("Stock balance not found"));

            if (!balance.hasSufficientStock(item.getQuantity())) {
                throw new InsufficientStockException(item.getProduct().getName(), event.getFromWarehouse().getName());
            }

            balance.setCurrentQty(balance.getCurrentQty().subtract(item.getQuantity()));
            stockBalanceRepository.save(balance);

            // Create ledger entry
            createLedgerEntry(event, item, event.getFromWarehouse(), BigDecimal.ZERO, item.getQuantity(), user);
        }
    }

    private void processTransfer(StockEvent event, User user) {
        for (StockEventItem item : event.getItems()) {
            // Deduct from source warehouse
            StockBalance fromBalance = stockBalanceRepository
                .findByWarehouseIdAndProductIdForUpdate(event.getFromWarehouse().getId(), item.getProduct().getId())
                .orElseThrow(() -> new BusinessException("Stock balance not found in source warehouse"));

            if (!fromBalance.hasSufficientStock(item.getQuantity())) {
                throw new InsufficientStockException(item.getProduct().getName(), event.getFromWarehouse().getName());
            }

            fromBalance.setCurrentQty(fromBalance.getCurrentQty().subtract(item.getQuantity()));
            stockBalanceRepository.save(fromBalance);

            // Add to destination warehouse
            StockBalance toBalance = stockBalanceRepository
                .findByWarehouseIdAndProductIdForUpdate(event.getToWarehouse().getId(), item.getProduct().getId())
                .orElseGet(() -> StockBalance.builder()
                    .warehouse(event.getToWarehouse())
                    .product(item.getProduct())
                    .build());

            toBalance.setCurrentQty(toBalance.getCurrentQty().add(item.getQuantity()));
            stockBalanceRepository.save(toBalance);

            // Create ledger entries
            createLedgerEntry(event, item, event.getFromWarehouse(), BigDecimal.ZERO, item.getQuantity(), user);
            createLedgerEntry(event, item, event.getToWarehouse(), item.getQuantity(), BigDecimal.ZERO, user);
        }
    }

    private void processAdjustment(StockEvent event, User user) {
        Warehouse warehouse = event.getToWarehouse() != null ? event.getToWarehouse() : event.getFromWarehouse();
        boolean isIncrease = event.getToWarehouse() != null;

        for (StockEventItem item : event.getItems()) {
            StockBalance balance = stockBalanceRepository
                .findByWarehouseIdAndProductIdForUpdate(warehouse.getId(), item.getProduct().getId())
                .orElseGet(() -> StockBalance.builder()
                    .warehouse(warehouse)
                    .product(item.getProduct())
                    .build());

            if (isIncrease) {
                balance.setCurrentQty(balance.getCurrentQty().add(item.getQuantity()));
                createLedgerEntry(event, item, warehouse, item.getQuantity(), BigDecimal.ZERO, user);
            } else {
                balance.setCurrentQty(balance.getCurrentQty().subtract(item.getQuantity()));
                createLedgerEntry(event, item, warehouse, BigDecimal.ZERO, item.getQuantity(), user);
            }

            stockBalanceRepository.save(balance);
        }
    }

    private void processReturn(StockEvent event, User user) {
        // Return can be either IN (from customer) or OUT (to supplier)
        if (event.getToWarehouse() != null) {
            processImport(event, user);
        } else {
            processExport(event, user);
        }
    }

    private void createLedgerEntry(StockEvent event, StockEventItem item, Warehouse warehouse,
                                   BigDecimal qtyIn, BigDecimal qtyOut, User user) {
        InventoryLedger ledger = InventoryLedger.builder()
            .stockEvent(event)
            .stockEventItem(item)
            .warehouse(warehouse)
            .product(item.getProduct())
            .qtyIn(qtyIn)
            .qtyOut(qtyOut)
            .unitCost(item.getUnitPrice())
            .postedAt(OffsetDateTime.now())
            .postedBy(user)
            .build();

        inventoryLedgerRepository.save(ledger);
    }

    private String generateReferenceCode(StockEventType eventType) {
        String prefix = switch (eventType) {
            case IMPORT -> "IMP";
            case EXPORT -> "EXP";
            case TRANSFER -> "TRF";
            case ADJUSTMENT -> "ADJ";
            case RETURN -> "RET";
        };

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long sequence = stockEventRepository.getNextSequenceForToday(eventType);

        return String.format("%s-%s-%04d", prefix, date, sequence);
    }

    private void validateImportRequest(CreateStockEventRequest request) {
        if (request.getToWarehouseId() == null) {
            throw new BusinessException("To warehouse is required for IMPORT");
        }
    }

    private void validateExportRequest(CreateStockEventRequest request) {
        if (request.getFromWarehouseId() == null) {
            throw new BusinessException("From warehouse is required for EXPORT");
        }
    }

    // Get stock event by ID
    public StockEventResponse getEventById(Long eventId) {
        StockEvent event = stockEventRepository.findById(eventId)
            .orElseThrow(() -> new EntityNotFoundException("Stock event not found: " + eventId));
        return StockEventResponse.fromEntity(event);
    }

    // Get all events with filters
    public PageResponse<StockEventResponse> getEvents(StockEventType eventType, StockEventStatus status,
                                                       Long warehouseId, OffsetDateTime startDate,
                                                       OffsetDateTime endDate, Pageable pageable) {
        Page<StockEvent> page = stockEventRepository.findWithFilters(
            eventType, status, warehouseId, startDate, endDate, pageable);
        return PageResponse.of(page, page.getContent().stream()
            .map(StockEventResponse::fromEntity)
            .toList());
    }

    // Cancel stock event
    @Transactional
    public StockEventResponse cancelEvent(Long eventId) {
        StockEvent event = stockEventRepository.findById(eventId)
            .orElseThrow(() -> new EntityNotFoundException("Stock event not found: " + eventId));

        if (!event.isPending()) {
            throw new BusinessException("Can only cancel PENDING events");
        }

        event.cancel();
        event = stockEventRepository.save(event);

        log.info("Stock event cancelled: {}", eventId);
        return StockEventResponse.fromEntity(event);
    }
}
