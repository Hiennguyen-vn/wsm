package com.wsm.repository;

import com.wsm.entity.InventoryLedger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface InventoryLedgerRepository extends JpaRepository<InventoryLedger, Long> {

    // UC14: Transaction History
    @Query("SELECT il FROM InventoryLedger il " +
           "JOIN FETCH il.stockEvent se " +
           "JOIN FETCH il.warehouse w " +
           "JOIN FETCH il.product p " +
           "WHERE il.product.id = :productId " +
           "ORDER BY il.postedAt DESC")
    Page<InventoryLedger> findByProductId(@Param("productId") Long productId, Pageable pageable);

    @Query("SELECT il FROM InventoryLedger il " +
           "JOIN FETCH il.stockEvent se " +
           "JOIN FETCH il.product p " +
           "WHERE il.warehouse.id = :warehouseId " +
           "ORDER BY il.postedAt DESC")
    Page<InventoryLedger> findByWarehouseId(@Param("warehouseId") Long warehouseId, Pageable pageable);

    @Query("SELECT il FROM InventoryLedger il " +
           "WHERE il.warehouse.id = :warehouseId AND il.product.id = :productId " +
           "ORDER BY il.postedAt DESC")
    Page<InventoryLedger> findByWarehouseIdAndProductId(
        @Param("warehouseId") Long warehouseId,
        @Param("productId") Long productId,
        Pageable pageable);

    // Get ledger entries by date range
    @Query("SELECT il FROM InventoryLedger il " +
           "WHERE il.postedAt BETWEEN :startDate AND :endDate " +
           "ORDER BY il.postedAt DESC")
    Page<InventoryLedger> findByDateRange(
        @Param("startDate") OffsetDateTime startDate,
        @Param("endDate") OffsetDateTime endDate,
        Pageable pageable);

    // Calculate balance from ledger (for rebuild)
    @Query("SELECT COALESCE(SUM(il.qtyIn) - SUM(il.qtyOut), 0) " +
           "FROM InventoryLedger il " +
           "WHERE il.warehouse.id = :warehouseId AND il.product.id = :productId")
    BigDecimal calculateBalanceFromLedger(
        @Param("warehouseId") Long warehouseId,
        @Param("productId") Long productId);

    // Get entries by stock event
    List<InventoryLedger> findByStockEventId(Long stockEventId);
}
