package com.wsm.repository;

import com.wsm.entity.Warehouse;
import com.wsm.entity.enums.EntityStatus;
import com.wsm.entity.enums.WarehouseType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    Optional<Warehouse> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT w FROM Warehouse w WHERE w.deletedAt IS NULL AND w.status = :status")
    Page<Warehouse> findByStatus(@Param("status") EntityStatus status, Pageable pageable);

    @Query("SELECT w FROM Warehouse w WHERE w.deletedAt IS NULL AND w.type = :type")
    Page<Warehouse> findByType(@Param("type") WarehouseType type, Pageable pageable);

    @Query("SELECT w FROM Warehouse w WHERE w.deletedAt IS NULL")
    Page<Warehouse> findAllActive(Pageable pageable);

    @Query("SELECT w FROM Warehouse w WHERE w.deletedAt IS NULL AND w.status = 'ACTIVE' ORDER BY w.name")
    List<Warehouse> findAllActiveWarehouses();

    @Query("SELECT w FROM Warehouse w WHERE w.deletedAt IS NULL AND w.manager.id = :managerId")
    List<Warehouse> findByManagerId(@Param("managerId") Long managerId);
}
