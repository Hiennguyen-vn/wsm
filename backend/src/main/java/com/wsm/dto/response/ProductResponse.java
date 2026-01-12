package com.wsm.dto.response;

import com.wsm.entity.Product;
import com.wsm.entity.enums.EntityStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
public class ProductResponse {

    private Long id;
    private String sku;
    private String code;
    private String name;
    private String unit;
    private Long categoryId;
    private String categoryName;
    private BigDecimal costPrice;
    private BigDecimal sellingPrice;
    private BigDecimal minStockLevel;
    private EntityStatus status;
    private String description;
    private String imageUrl;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static ProductResponse fromEntity(Product product) {
        return ProductResponse.builder()
            .id(product.getId())
            .sku(product.getSku())
            .code(product.getCode())
            .name(product.getName())
            .unit(product.getUnit())
            .categoryId(product.getCategory().getId())
            .categoryName(product.getCategory().getName())
            .costPrice(product.getCostPrice())
            .sellingPrice(product.getSellingPrice())
            .minStockLevel(product.getMinStockLevel())
            .status(product.getStatus())
            .description(product.getDescription())
            .imageUrl(product.getImageUrl())
            .createdAt(product.getCreatedAt())
            .updatedAt(product.getUpdatedAt())
            .build();
    }
}
