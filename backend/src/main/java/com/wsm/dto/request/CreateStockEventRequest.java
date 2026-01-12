package com.wsm.dto.request;

import com.wsm.entity.enums.StockEventType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateStockEventRequest {

    @NotNull(message = "Event type is required")
    private StockEventType eventType;

    private Long fromWarehouseId;

    private Long toWarehouseId;

    private Long fromPartnerId;

    private Long toPartnerId;

    private String description;

    @NotEmpty(message = "At least one item is required")
    @Valid
    private List<StockEventItemRequest> items;
}
