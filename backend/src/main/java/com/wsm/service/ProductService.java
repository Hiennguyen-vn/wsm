package com.wsm.service;

import com.wsm.dto.request.CreateProductRequest;
import com.wsm.dto.request.UpdateProductRequest;
import com.wsm.dto.response.PageResponse;
import com.wsm.dto.response.ProductResponse;
import com.wsm.entity.Category;
import com.wsm.entity.Product;
import com.wsm.exception.BusinessException;
import com.wsm.repository.CategoryRepository;
import com.wsm.repository.ProductRepository;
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
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // UC05: Add New Product
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        log.info("Creating new product: {}", request.getCode());

        if (productRepository.existsByCode(request.getCode())) {
            throw new BusinessException("Product code already exists: " + request.getCode());
        }

        if (productRepository.existsBySku(request.getSku())) {
            throw new BusinessException("Product SKU already exists: " + request.getSku());
        }

        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + request.getCategoryId()));

        Product product = Product.builder()
            .sku(request.getSku())
            .code(request.getCode())
            .name(request.getName())
            .unit(request.getUnit())
            .category(category)
            .costPrice(request.getCostPrice())
            .sellingPrice(request.getSellingPrice())
            .minStockLevel(request.getMinStockLevel())
            .description(request.getDescription())
            .imageUrl(request.getImageUrl())
            .build();

        product = productRepository.save(product);
        log.info("Product created successfully: {}", product.getId());

        return ProductResponse.fromEntity(product);
    }

    // UC06: Edit Product Information
    @Transactional
    public ProductResponse updateProduct(Long productId, UpdateProductRequest request) {
        log.info("Updating product: {}", productId);

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));

        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getUnit() != null) {
            product.setUnit(request.getUnit());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found: " + request.getCategoryId()));
            product.setCategory(category);
        }
        if (request.getCostPrice() != null) {
            product.setCostPrice(request.getCostPrice());
        }
        if (request.getSellingPrice() != null) {
            product.setSellingPrice(request.getSellingPrice());
        }
        if (request.getMinStockLevel() != null) {
            product.setMinStockLevel(request.getMinStockLevel());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }

        product = productRepository.save(product);
        log.info("Product updated successfully: {}", productId);

        return ProductResponse.fromEntity(product);
    }

    // UC07: Delete Product
    @Transactional
    public void deleteProduct(Long productId) {
        log.info("Deleting product: {}", productId);

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));

        // Check if product has transaction history
        if (productRepository.hasTransactionHistory(productId)) {
            // Switch to Inactive instead of deleting
            log.info("Product has transaction history, switching to INACTIVE: {}", productId);
            product.softDelete();
            productRepository.save(product);
        } else {
            // Hard delete if no transactions
            productRepository.delete(product);
        }

        log.info("Product deleted/deactivated successfully: {}", productId);
    }

    // UC08: Search Product
    public PageResponse<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        Page<Product> page = productRepository.searchByKeyword(keyword, pageable);
        return PageResponse.of(page, page.getContent().stream()
            .map(ProductResponse::fromEntity)
            .toList());
    }

    // UC09: Categorize Products
    public PageResponse<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {
        Page<Product> page = productRepository.findByCategory(categoryId, pageable);
        return PageResponse.of(page, page.getContent().stream()
            .map(ProductResponse::fromEntity)
            .toList());
    }

    // Get product by ID
    public ProductResponse getProductById(Long productId) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));
        return ProductResponse.fromEntity(product);
    }

    // Get all products
    public PageResponse<ProductResponse> getAllProducts(Pageable pageable) {
        Page<Product> page = productRepository.findAllActive(pageable);
        return PageResponse.of(page, page.getContent().stream()
            .map(ProductResponse::fromEntity)
            .toList());
    }

    // Get all active products (for dropdown)
    public List<ProductResponse> getAllActiveProducts() {
        return productRepository.findAllActiveProducts().stream()
            .map(ProductResponse::fromEntity)
            .toList();
    }
}
