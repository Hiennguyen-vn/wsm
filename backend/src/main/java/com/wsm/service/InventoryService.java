package com.wsm.service;

import com.wsm.dto.response.LowStockAlertResponse;
import com.wsm.dto.response.PageResponse;
import com.wsm.dto.response.StockBalanceResponse;
import com.wsm.entity.InventoryLedger;
import com.wsm.entity.StockBalance;
import com.wsm.repository.InventoryLedgerRepository;
import com.wsm.repository.StockBalanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final StockBalanceRepository stockBalanceRepository;
    private final InventoryLedgerRepository inventoryLedgerRepository;

    // UC12: View Stock in Real Time
    public PageResponse<StockBalanceResponse> getStockBalance(Long warehouseId, Pageable pageable) {
        Page<StockBalance> page;
        
        if (warehouseId != null) {
            page = stockBalanceRepository.findByWarehouseId(warehouseId, pageable);
        } else {
            page = stockBalanceRepository.findAllWithDetails(pageable);
        }

        return PageResponse.of(page, page.getContent().stream()
            .map(StockBalanceResponse::fromEntity)
            .toList());
    }

    // UC13: Low Stock Alert
    public List<LowStockAlertResponse> getLowStockAlerts() {
        List<StockBalance> lowStockItems = stockBalanceRepository.findLowStockItems();
        
        return lowStockItems.stream()
            .map(LowStockAlertResponse::fromEntity)
            .toList();
    }

    public List<LowStockAlertResponse> getLowStockAlertsByWarehouse(Long warehouseId) {
        List<StockBalance> lowStockItems = stockBalanceRepository.findLowStockItemsByWarehouse(warehouseId);
        
        return lowStockItems.stream()
            .map(LowStockAlertResponse::fromEntity)
            .toList();
    }

    // UC14: View Product Transaction History
    public PageResponse<TransactionHistoryResponse> getTransactionHistory(
            Long productId, Long warehouseId, OffsetDateTime startDate, 
            OffsetDateTime endDate, Pageable pageable) {
        
        Page<InventoryLedger> page;
        
        if (productId != null && warehouseId != null) {
            page = inventoryLedgerRepository.findByWarehouseIdAndProductId(warehouseId, productId, pageable);
        } else if (productId != null) {
            page = inventoryLedgerRepository.findByProductId(productId, pageable);
        } else if (warehouseId != null) {
            page = inventoryLedgerRepository.findByWarehouseId(warehouseId, pageable);
        } else if (startDate != null && endDate != null) {
            page = inventoryLedgerRepository.findByDateRange(startDate, endDate, pageable);
        } else {
            page = inventoryLedgerRepository.findAll(pageable);
        }

        return PageResponse.of(page, page.getContent().stream()
            .map(TransactionHistoryResponse::fromEntity)
            .toList());
    }

    // Inner class for transaction history response
    @lombok.Data
    @lombok.Builder
    public static class TransactionHistoryResponse {
        private Long id;
        private Long stockEventId;
        private String referenceCode;
        private String eventType;
        private Long warehouseId;
        private String warehouseName;
        private Long productId;
        private String productCode;
        private String productName;
        private java.math.BigDecimal qtyIn;
        private java.math.BigDecimal qtyOut;
        private java.math.BigDecimal unitCost;
        private OffsetDateTime postedAt;
        private String postedByName;

        public static TransactionHistoryResponse fromEntity(InventoryLedger ledger) {
            return TransactionHistoryResponse.builder()
                .id(ledger.getId())
                .stockEventId(ledger.getStockEvent().getId())
                .referenceCode(ledger.getStockEvent().getReferenceCode())
                .eventType(ledger.getStockEvent().getEventType().name())
                .warehouseId(ledger.getWarehouse().getId())
                .warehouseName(ledger.getWarehouse().getName())
                .productId(ledger.getProduct().getId())
                .productCode(ledger.getProduct().getCode())
                .productName(ledger.getProduct().getName())
                .qtyIn(ledger.getQtyIn())
                .qtyOut(ledger.getQtyOut())
                .unitCost(ledger.getUnitCost())
                .postedAt(ledger.getPostedAt())
                .postedByName(ledger.getPostedBy().getName())
                .build();
        }
    }
}
