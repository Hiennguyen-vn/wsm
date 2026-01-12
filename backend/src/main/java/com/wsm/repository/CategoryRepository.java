package com.wsm.repository;

import com.wsm.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT c FROM Category c WHERE c.deletedAt IS NULL AND c.parent IS NULL ORDER BY c.name")
    List<Category> findRootCategories();

    @Query("SELECT c FROM Category c WHERE c.deletedAt IS NULL AND c.parent.id = :parentId ORDER BY c.name")
    List<Category> findByParentId(@Param("parentId") Long parentId);

    @Query("SELECT c FROM Category c WHERE c.deletedAt IS NULL")
    Page<Category> findAllActive(Pageable pageable);

    @Query("SELECT c FROM Category c WHERE c.deletedAt IS NULL AND c.status = 'ACTIVE' ORDER BY c.name")
    List<Category> findAllActiveCategories();
}
