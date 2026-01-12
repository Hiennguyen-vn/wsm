package com.wsm.repository;

import com.wsm.entity.Product;
import com.wsm.entity.enums.EntityStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByCode(String code);

    Optional<Product> findBySku(String sku);

    boolean existsByCode(String code);

    boolean existsBySku(String sku);

    // UC08: Search Product by code or name
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND " +
           "(LOWER(p.code) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // UC09: Categorize Products
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.category.id = :categoryId")
    Page<Product> findByCategory(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.status = :status")
    Page<Product> findByStatus(@Param("status") EntityStatus status, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL")
    Page<Product> findAllActive(Pageable pageable);

    // For checking if product has transactions (UC07)
    @Query("SELECT CASE WHEN COUNT(sei) > 0 THEN true ELSE false END FROM StockEventItem sei WHERE sei.product.id = :productId")
    boolean hasTransactionHistory(@Param("productId") Long productId);

    // Get all products (for dropdown)
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.status = 'ACTIVE' ORDER BY p.name")
    List<Product> findAllActiveProducts();
}
