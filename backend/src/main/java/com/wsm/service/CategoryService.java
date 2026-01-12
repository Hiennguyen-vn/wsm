package com.wsm.service;

import com.wsm.entity.Category;
import com.wsm.entity.enums.EntityStatus;
import com.wsm.exception.BusinessException;
import com.wsm.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        log.info("Creating category: {}", request.getCode());

        if (categoryRepository.existsByCode(request.getCode())) {
            throw new BusinessException("Category code already exists: " + request.getCode());
        }

        Category category = Category.builder()
            .code(request.getCode())
            .name(request.getName())
            .description(request.getDescription())
            .build();

        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                .orElseThrow(() -> new EntityNotFoundException("Parent category not found"));
            category.setParent(parent);
        }

        category = categoryRepository.save(category);
        log.info("Category created: {}", category.getId());

        return CategoryResponse.fromEntity(category);
    }

    @Transactional
    public CategoryResponse updateCategory(Long categoryId, UpdateCategoryRequest request) {
        log.info("Updating category: {}", categoryId);

        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + categoryId));

        if (request.getName() != null) {
            category.setName(request.getName());
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            category.setStatus(request.getStatus());
        }
        if (request.getParentId() != null) {
            if (request.getParentId().equals(categoryId)) {
                throw new BusinessException("Category cannot be its own parent");
            }
            Category parent = categoryRepository.findById(request.getParentId())
                .orElseThrow(() -> new EntityNotFoundException("Parent category not found"));
            category.setParent(parent);
        }

        category = categoryRepository.save(category);
        log.info("Category updated: {}", categoryId);

        return CategoryResponse.fromEntity(category);
    }

    public CategoryResponse getCategoryById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + categoryId));
        return CategoryResponse.fromEntity(category);
    }

    public Page<CategoryResponse> getAllCategories(Pageable pageable) {
        return categoryRepository.findAllActive(pageable)
            .map(CategoryResponse::fromEntity);
    }

    public List<CategoryResponse> getAllActiveCategories() {
        return categoryRepository.findAllActiveCategories().stream()
            .map(CategoryResponse::fromEntity)
            .toList();
    }

    public List<CategoryResponse> getRootCategories() {
        return categoryRepository.findRootCategories().stream()
            .map(CategoryResponse::fromEntity)
            .toList();
    }

    public List<CategoryResponse> getChildCategories(Long parentId) {
        return categoryRepository.findByParentId(parentId).stream()
            .map(CategoryResponse::fromEntity)
            .toList();
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + categoryId));
        category.softDelete();
        categoryRepository.save(category);
        log.info("Category soft deleted: {}", categoryId);
    }

    // Inner DTOs
    @lombok.Data
    public static class CreateCategoryRequest {
        private String code;
        private String name;
        private String description;
        private Long parentId;
    }

    @lombok.Data
    public static class UpdateCategoryRequest {
        private String name;
        private String description;
        private EntityStatus status;
        private Long parentId;
    }

    @lombok.Data
    @lombok.Builder
    public static class CategoryResponse {
        private Long id;
        private String code;
        private String name;
        private String description;
        private EntityStatus status;
        private Long parentId;
        private String parentName;

        public static CategoryResponse fromEntity(Category c) {
            return CategoryResponse.builder()
                .id(c.getId())
                .code(c.getCode())
                .name(c.getName())
                .description(c.getDescription())
                .status(c.getStatus())
                .parentId(c.getParent() != null ? c.getParent().getId() : null)
                .parentName(c.getParent() != null ? c.getParent().getName() : null)
                .build();
        }
    }
}
