package com.wsm.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateProductRequest {

    @Size(max = 255, message = "Name must be less than 255 characters")
    private String name;

    @Size(max = 50, message = "Unit must be less than 50 characters")
    private String unit;

    private Long categoryId;

    @DecimalMin(value = "0", message = "Cost price must be >= 0")
    private BigDecimal costPrice;

    @DecimalMin(value = "0", message = "Selling price must be >= 0")
    private BigDecimal sellingPrice;

    @DecimalMin(value = "0", message = "Min stock level must be >= 0")
    private BigDecimal minStockLevel;

    private String description;

    private String imageUrl;
}
