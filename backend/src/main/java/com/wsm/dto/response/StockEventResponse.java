package com.wsm.dto.response;

import com.wsm.entity.StockEvent;
import com.wsm.entity.enums.StockEventStatus;
import com.wsm.entity.enums.StockEventType;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
public class StockEventResponse {

    private Long id;
    private String referenceCode;
    private StockEventType eventType;
    private StockEventStatus status;
    
    private Long fromWarehouseId;
    private String fromWarehouseName;
    private Long toWarehouseId;
    private String toWarehouseName;
    
    private Long fromPartnerId;
    private String fromPartnerName;
    private Long toPartnerId;
    private String toPartnerName;
    
    private String description;
    private String createdByName;
    private String confirmedByName;
    private OffsetDateTime confirmedAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    
    private List<StockEventItemResponse> items;

    public static StockEventResponse fromEntity(StockEvent event) {
        return StockEventResponse.builder()
            .id(event.getId())
            .referenceCode(event.getReferenceCode())
            .eventType(event.getEventType())
            .status(event.getStatus())
            .fromWarehouseId(event.getFromWarehouse() != null ? event.getFromWarehouse().getId() : null)
            .fromWarehouseName(event.getFromWarehouse() != null ? event.getFromWarehouse().getName() : null)
            .toWarehouseId(event.getToWarehouse() != null ? event.getToWarehouse().getId() : null)
            .toWarehouseName(event.getToWarehouse() != null ? event.getToWarehouse().getName() : null)
            .fromPartnerId(event.getFromPartner() != null ? event.getFromPartner().getId() : null)
            .fromPartnerName(event.getFromPartner() != null ? event.getFromPartner().getName() : null)
            .toPartnerId(event.getToPartner() != null ? event.getToPartner().getId() : null)
            .toPartnerName(event.getToPartner() != null ? event.getToPartner().getName() : null)
            .description(event.getDescription())
            .createdByName(event.getCreatedBy().getName())
            .confirmedByName(event.getConfirmedBy() != null ? event.getConfirmedBy().getName() : null)
            .confirmedAt(event.getConfirmedAt())
            .createdAt(event.getCreatedAt())
            .updatedAt(event.getUpdatedAt())
            .items(event.getItems().stream()
                .map(StockEventItemResponse::fromEntity)
                .collect(Collectors.toList()))
            .build();
    }
}
