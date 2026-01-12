package com.wsm.repository;

import com.wsm.entity.Partner;
import com.wsm.entity.enums.PartnerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PartnerRepository extends JpaRepository<Partner, Long> {

    Optional<Partner> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT p FROM Partner p WHERE p.deletedAt IS NULL AND p.type = :type")
    Page<Partner> findByType(@Param("type") PartnerType type, Pageable pageable);

    @Query("SELECT p FROM Partner p WHERE p.deletedAt IS NULL")
    Page<Partner> findAllActive(Pageable pageable);

    // Get suppliers (for import)
    @Query("SELECT p FROM Partner p WHERE p.deletedAt IS NULL AND p.status = 'ACTIVE' AND (p.type = 'SUPPLIER' OR p.type = 'BOTH') ORDER BY p.name")
    List<Partner> findAllSuppliers();

    // Get customers (for export)
    @Query("SELECT p FROM Partner p WHERE p.deletedAt IS NULL AND p.status = 'ACTIVE' AND (p.type = 'CUSTOMER' OR p.type = 'BOTH') ORDER BY p.name")
    List<Partner> findAllCustomers();
}
