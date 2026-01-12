package com.wsm.dto.response;

import com.wsm.entity.StockBalance;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class LowStockAlertResponse {

    private Long productId;
    private String productCode;
    private String productName;
    private String productUnit;
    private Long warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private BigDecimal currentQty;
    private BigDecimal minStockLevel;
    private BigDecimal shortfall;

    public static LowStockAlertResponse fromEntity(StockBalance sb) {
        BigDecimal minLevel = sb.getProduct().getMinStockLevel();
        BigDecimal shortfall = minLevel.subtract(sb.getCurrentQty());
        
        return LowStockAlertResponse.builder()
            .productId(sb.getProduct().getId())
            .productCode(sb.getProduct().getCode())
            .productName(sb.getProduct().getName())
            .productUnit(sb.getProduct().getUnit())
            .warehouseId(sb.getWarehouse().getId())
            .warehouseCode(sb.getWarehouse().getCode())
            .warehouseName(sb.getWarehouse().getName())
            .currentQty(sb.getCurrentQty())
            .minStockLevel(minLevel)
            .shortfall(shortfall.compareTo(BigDecimal.ZERO) > 0 ? shortfall : BigDecimal.ZERO)
            .build();
    }
}
