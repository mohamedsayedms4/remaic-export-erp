package com.erp.repository;

import com.erp.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // ── By Owner ──────────────────────────────────────────────────
    List<Product> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    Page<Product> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId, Pageable pageable);
    
    List<Product> findByOwnerTypeAndOwnerIdAndIsActiveTrue(String ownerType, Long ownerId);
    Page<Product> findByOwnerTypeAndOwnerIdAndIsActiveTrue(String ownerType, Long ownerId, Pageable pageable);
    
    List<Product> findByOwnerTypeAndOwnerIdAndCategory(String ownerType, Long ownerId, String category);
    Page<Product> findByOwnerTypeAndOwnerIdAndCategory(String ownerType, Long ownerId, String category, Pageable pageable);
    
    List<Product> findByOwnerType(String ownerType);
    Page<Product> findByOwnerType(String ownerType, Pageable pageable);

    // ── By SKU ────────────────────────────────────────────────────
    Optional<Product> findBySku(String sku);
    Optional<Product> findByOwnerTypeAndOwnerIdAndSku(String ownerType, Long ownerId, String sku);
    boolean existsBySku(String sku);
    boolean existsByOwnerTypeAndOwnerIdAndSku(String ownerType, Long ownerId, String sku);

    // ── By Category ───────────────────────────────────────────────
    List<Product> findByCategory(String category);
    Page<Product> findByCategory(String category, Pageable pageable);
    
    List<Product> findByOwnerTypeAndOwnerIdAndCategoryAndIsActiveTrue(
            String ownerType, Long ownerId, String category);
    Page<Product> findByOwnerTypeAndOwnerIdAndCategoryAndIsActiveTrue(
            String ownerType, Long ownerId, String category, Pageable pageable);

    // ── Active ────────────────────────────────────────────────────
    List<Product> findByIsActiveTrue();
    Page<Product> findByIsActiveTrue(Pageable pageable);
}

