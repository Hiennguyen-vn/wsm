package com.wsm.service;

import com.wsm.entity.Address;
import com.wsm.entity.User;
import com.wsm.entity.Warehouse;
import com.wsm.entity.enums.EntityStatus;
import com.wsm.entity.enums.WarehouseType;
import com.wsm.exception.BusinessException;
import com.wsm.repository.AddressRepository;
import com.wsm.repository.UserRepository;
import com.wsm.repository.WarehouseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Transactional
    public WarehouseResponse createWarehouse(CreateWarehouseRequest request) {
        log.info("Creating warehouse: {}", request.getCode());

        if (warehouseRepository.existsByCode(request.getCode())) {
            throw new BusinessException("Warehouse code already exists: " + request.getCode());
        }

        Warehouse warehouse = Warehouse.builder()
            .code(request.getCode())
            .name(request.getName())
            .type(request.getType())
            .capacityArea(request.getCapacityArea())
            .build();

        if (request.getAddressId() != null) {
            Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new EntityNotFoundException("Address not found"));
            warehouse.setAddress(address);
        }

        if (request.getManagerId() != null) {
            User manager = userRepository.findById(request.getManagerId())
                .orElseThrow(() -> new EntityNotFoundException("Manager not found"));
            warehouse.setManager(manager);
        }

        warehouse = warehouseRepository.save(warehouse);
        log.info("Warehouse created: {}", warehouse.getId());

        return WarehouseResponse.fromEntity(warehouse);
    }

    @Transactional
    public WarehouseResponse updateWarehouse(Long warehouseId, UpdateWarehouseRequest request) {
        log.info("Updating warehouse: {}", warehouseId);

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
            .orElseThrow(() -> new EntityNotFoundException("Warehouse not found: " + warehouseId));

        if (request.getName() != null) {
            warehouse.setName(request.getName());
        }
        if (request.getType() != null) {
            warehouse.setType(request.getType());
        }
        if (request.getCapacityArea() != null) {
            warehouse.setCapacityArea(request.getCapacityArea());
        }
        if (request.getStatus() != null) {
            warehouse.setStatus(request.getStatus());
        }
        if (request.getAddressId() != null) {
            Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new EntityNotFoundException("Address not found"));
            warehouse.setAddress(address);
        }
        if (request.getManagerId() != null) {
            User manager = userRepository.findById(request.getManagerId())
                .orElseThrow(() -> new EntityNotFoundException("Manager not found"));
            warehouse.setManager(manager);
        }

        warehouse = warehouseRepository.save(warehouse);
        log.info("Warehouse updated: {}", warehouseId);

        return WarehouseResponse.fromEntity(warehouse);
    }

    public WarehouseResponse getWarehouseById(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
            .orElseThrow(() -> new EntityNotFoundException("Warehouse not found: " + warehouseId));
        return WarehouseResponse.fromEntity(warehouse);
    }

    public Page<WarehouseResponse> getAllWarehouses(Pageable pageable) {
        return warehouseRepository.findAllActive(pageable)
            .map(WarehouseResponse::fromEntity);
    }

    public List<WarehouseResponse> getAllActiveWarehouses() {
        return warehouseRepository.findAllActiveWarehouses().stream()
            .map(WarehouseResponse::fromEntity)
            .toList();
    }

    @Transactional
    public void deleteWarehouse(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
            .orElseThrow(() -> new EntityNotFoundException("Warehouse not found: " + warehouseId));
        warehouse.softDelete();
        warehouseRepository.save(warehouse);
        log.info("Warehouse soft deleted: {}", warehouseId);
    }

    // Inner DTOs
    @lombok.Data
    public static class CreateWarehouseRequest {
        private String code;
        private String name;
        private WarehouseType type;
        private BigDecimal capacityArea;
        private Long addressId;
        private Long managerId;
    }

    @lombok.Data
    public static class UpdateWarehouseRequest {
        private String name;
        private WarehouseType type;
        private BigDecimal capacityArea;
        private EntityStatus status;
        private Long addressId;
        private Long managerId;
    }

    @lombok.Data
    @lombok.Builder
    public static class WarehouseResponse {
        private Long id;
        private String code;
        private String name;
        private WarehouseType type;
        private EntityStatus status;
        private BigDecimal capacityArea;
        private Long addressId;
        private Long managerId;
        private String managerName;

        public static WarehouseResponse fromEntity(Warehouse w) {
            return WarehouseResponse.builder()
                .id(w.getId())
                .code(w.getCode())
                .name(w.getName())
                .type(w.getType())
                .status(w.getStatus())
                .capacityArea(w.getCapacityArea())
                .addressId(w.getAddress() != null ? w.getAddress().getId() : null)
                .managerId(w.getManager() != null ? w.getManager().getId() : null)
                .managerName(w.getManager() != null ? w.getManager().getName() : null)
                .build();
        }
    }
}
