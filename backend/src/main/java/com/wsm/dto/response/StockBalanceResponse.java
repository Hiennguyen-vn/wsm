package com.wsm.dto.response;

import com.wsm.entity.StockBalance;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
public class StockBalanceResponse {

    private Long id;
    private Long warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private Long productId;
    private String productCode;
    private String productName;
    private String productUnit;
    private BigDecimal currentQty;
    private BigDecimal reservedQty;
    private BigDecimal availableQty;
    private BigDecimal minStockLevel;
    private boolean lowStock;
    private OffsetDateTime updatedAt;

    public static StockBalanceResponse fromEntity(StockBalance sb) {
        BigDecimal minLevel = sb.getProduct().getMinStockLevel();
        return StockBalanceResponse.builder()
            .id(sb.getId())
            .warehouseId(sb.getWarehouse().getId())
            .warehouseCode(sb.getWarehouse().getCode())
            .warehouseName(sb.getWarehouse().getName())
            .productId(sb.getProduct().getId())
            .productCode(sb.getProduct().getCode())
            .productName(sb.getProduct().getName())
            .productUnit(sb.getProduct().getUnit())
            .currentQty(sb.getCurrentQty())
            .reservedQty(sb.getReservedQty())
            .availableQty(sb.getAvailableQty())
            .minStockLevel(minLevel)
            .lowStock(sb.getCurrentQty().compareTo(minLevel) <= 0)
            .updatedAt(sb.getUpdatedAt())
            .build();
    }
}
