package com.wsm.repository;

import com.wsm.entity.Reservation;
import com.wsm.entity.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r WHERE r.status = :status")
    Page<Reservation> findByStatus(@Param("status") ReservationStatus status, Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE r.warehouse.id = :warehouseId AND r.product.id = :productId AND r.status = 'ACTIVE'")
    List<Reservation> findActiveReservations(
        @Param("warehouseId") Long warehouseId,
        @Param("productId") Long productId);

    @Query("SELECT COALESCE(SUM(r.quantity), 0) FROM Reservation r " +
           "WHERE r.warehouse.id = :warehouseId AND r.product.id = :productId AND r.status = 'ACTIVE'")
    BigDecimal getTotalReservedQty(
        @Param("warehouseId") Long warehouseId,
        @Param("productId") Long productId);

    @Query("SELECT r FROM Reservation r WHERE r.referenceType = :referenceType AND r.referenceId = :referenceId")
    List<Reservation> findByReference(
        @Param("referenceType") String referenceType,
        @Param("referenceId") Long referenceId);
}
