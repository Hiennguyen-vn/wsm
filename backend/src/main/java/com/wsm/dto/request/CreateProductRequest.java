package com.wsm.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateProductRequest {

    @NotBlank(message = "SKU is required")
    @Size(max = 100, message = "SKU must be less than 100 characters")
    private String sku;

    @NotBlank(message = "Code is required")
    @Size(max = 50, message = "Code must be less than 50 characters")
    private String code;

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be less than 255 characters")
    private String name;

    @NotBlank(message = "Unit is required")
    @Size(max = 50, message = "Unit must be less than 50 characters")
    private String unit;

    @NotNull(message = "Category is required")
    private Long categoryId;

    @NotNull(message = "Cost price is required")
    @DecimalMin(value = "0", message = "Cost price must be >= 0")
    private BigDecimal costPrice;

    @NotNull(message = "Selling price is required")
    @DecimalMin(value = "0", message = "Selling price must be >= 0")
    private BigDecimal sellingPrice;

    @DecimalMin(value = "0", message = "Min stock level must be >= 0")
    private BigDecimal minStockLevel = BigDecimal.ZERO;

    private String description;

    private String imageUrl;
}
