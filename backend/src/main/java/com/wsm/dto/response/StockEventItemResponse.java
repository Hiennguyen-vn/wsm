package com.wsm.dto.response;

import com.wsm.entity.StockEventItem;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class StockEventItemResponse {

    private Long id;
    private Integer lineNo;
    private Long productId;
    private String productCode;
    private String productName;
    private String productUnit;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String locationId;
    private String lotNumber;
    private String serialNumber;

    public static StockEventItemResponse fromEntity(StockEventItem item) {
        return StockEventItemResponse.builder()
            .id(item.getId())
            .lineNo(item.getLineNo())
            .productId(item.getProduct().getId())
            .productCode(item.getProduct().getCode())
            .productName(item.getProduct().getName())
            .productUnit(item.getProduct().getUnit())
            .quantity(item.getQuantity())
            .unitPrice(item.getUnitPrice())
            .totalPrice(item.getTotalPrice())
            .locationId(item.getLocationId())
            .lotNumber(item.getLotNumber())
            .serialNumber(item.getSerialNumber())
            .build();
    }
}
