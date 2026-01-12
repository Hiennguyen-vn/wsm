package com.wsm.repository;

import com.wsm.entity.StockEvent;
import com.wsm.entity.enums.StockEventStatus;
import com.wsm.entity.enums.StockEventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
public interface StockEventRepository extends JpaRepository<StockEvent, Long> {

    Optional<StockEvent> findByReferenceCode(String referenceCode);

    boolean existsByReferenceCode(String referenceCode);

    // Filter by type
    @Query("SELECT se FROM StockEvent se WHERE se.eventType = :eventType ORDER BY se.createdAt DESC")
    Page<StockEvent> findByEventType(@Param("eventType") StockEventType eventType, Pageable pageable);

    // Filter by status
    @Query("SELECT se FROM StockEvent se WHERE se.status = :status ORDER BY se.createdAt DESC")
    Page<StockEvent> findByStatus(@Param("status") StockEventStatus status, Pageable pageable);

    // Filter by date range
    @Query("SELECT se FROM StockEvent se WHERE se.createdAt BETWEEN :startDate AND :endDate ORDER BY se.createdAt DESC")
    Page<StockEvent> findByDateRange(
        @Param("startDate") OffsetDateTime startDate,
        @Param("endDate") OffsetDateTime endDate,
        Pageable pageable);

    // Filter by warehouse (from or to)
    @Query("SELECT se FROM StockEvent se WHERE se.fromWarehouse.id = :warehouseId OR se.toWarehouse.id = :warehouseId ORDER BY se.createdAt DESC")
    Page<StockEvent> findByWarehouseId(@Param("warehouseId") Long warehouseId, Pageable pageable);

    // UC14: Transaction History by product
    @Query("SELECT DISTINCT se FROM StockEvent se " +
           "JOIN se.items sei " +
           "WHERE sei.product.id = :productId " +
           "ORDER BY se.createdAt DESC")
    Page<StockEvent> findByProductId(@Param("productId") Long productId, Pageable pageable);

    // Combined filters
    @Query("SELECT se FROM StockEvent se WHERE " +
           "(:eventType IS NULL OR se.eventType = :eventType) AND " +
           "(:status IS NULL OR se.status = :status) AND " +
           "(:warehouseId IS NULL OR se.fromWarehouse.id = :warehouseId OR se.toWarehouse.id = :warehouseId) AND " +
           "(:startDate IS NULL OR se.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR se.createdAt <= :endDate) " +
           "ORDER BY se.createdAt DESC")
    Page<StockEvent> findWithFilters(
        @Param("eventType") StockEventType eventType,
        @Param("status") StockEventStatus status,
        @Param("warehouseId") Long warehouseId,
        @Param("startDate") OffsetDateTime startDate,
        @Param("endDate") OffsetDateTime endDate,
        Pageable pageable);

    // Generate reference code
    @Query("SELECT COUNT(se) + 1 FROM StockEvent se WHERE se.eventType = :eventType AND FUNCTION('DATE', se.createdAt) = CURRENT_DATE")
    Long getNextSequenceForToday(@Param("eventType") StockEventType eventType);
}
