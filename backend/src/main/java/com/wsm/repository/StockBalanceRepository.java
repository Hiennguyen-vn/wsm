package com.wsm.repository;

import com.wsm.entity.StockBalance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockBalanceRepository extends JpaRepository<StockBalance, Long> {

    // UC12: View Stock
    @Query("SELECT sb FROM StockBalance sb " +
           "JOIN FETCH sb.warehouse w " +
           "JOIN FETCH sb.product p " +
           "WHERE w.deletedAt IS NULL AND p.deletedAt IS NULL")
    Page<StockBalance> findAllWithDetails(Pageable pageable);

    @Query("SELECT sb FROM StockBalance sb " +
           "JOIN FETCH sb.warehouse w " +
           "JOIN FETCH sb.product p " +
           "WHERE sb.warehouse.id = :warehouseId AND w.deletedAt IS NULL AND p.deletedAt IS NULL")
    Page<StockBalance> findByWarehouseId(@Param("warehouseId") Long warehouseId, Pageable pageable);

    Optional<StockBalance> findByWarehouseIdAndProductId(Long warehouseId, Long productId);

    // For locking during stock operations (avoid race condition)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT sb FROM StockBalance sb WHERE sb.warehouse.id = :warehouseId AND sb.product.id = :productId")
    Optional<StockBalance> findByWarehouseIdAndProductIdForUpdate(
        @Param("warehouseId") Long warehouseId,
        @Param("productId") Long productId);

    // UC13: Low Stock Alert
    @Query("SELECT sb FROM StockBalance sb " +
           "JOIN sb.product p " +
           "WHERE p.deletedAt IS NULL AND sb.currentQty <= p.minStockLevel")
    List<StockBalance> findLowStockItems();

    @Query("SELECT sb FROM StockBalance sb " +
           "JOIN sb.product p " +
           "WHERE sb.warehouse.id = :warehouseId AND p.deletedAt IS NULL AND sb.currentQty <= p.minStockLevel")
    List<StockBalance> findLowStockItemsByWarehouse(@Param("warehouseId") Long warehouseId);

    // Get total stock across all warehouses for a product
    @Query("SELECT COALESCE(SUM(sb.currentQty), 0) FROM StockBalance sb WHERE sb.product.id = :productId")
    BigDecimal getTotalStockByProduct(@Param("productId") Long productId);

    // Check stock availability
    @Query("SELECT CASE WHEN (sb.currentQty - sb.reservedQty) >= :requiredQty THEN true ELSE false END " +
           "FROM StockBalance sb WHERE sb.warehouse.id = :warehouseId AND sb.product.id = :productId")
    boolean hasAvailableStock(
        @Param("warehouseId") Long warehouseId,
        @Param("productId") Long productId,
        @Param("requiredQty") BigDecimal requiredQty);
}
