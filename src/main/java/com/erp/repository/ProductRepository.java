package com.erp.repository;

import com.erp.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // ── By Owner ──────────────────────────────────────────────────
    List<Product> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    List<Product> findByOwnerTypeAndOwnerIdAndIsActiveTrue(String ownerType, Long ownerId);
    List<Product> findByOwnerTypeAndOwnerIdAndCategory(String ownerType, Long ownerId, String category);
    List<Product> findByOwnerType(String ownerType);

    // ── By SKU ────────────────────────────────────────────────────
    Optional<Product> findBySku(String sku);
    Optional<Product> findByOwnerTypeAndOwnerIdAndSku(String ownerType, Long ownerId, String sku);
    boolean existsBySku(String sku);
    boolean existsByOwnerTypeAndOwnerIdAndSku(String ownerType, Long ownerId, String sku);

    // ── By Category ───────────────────────────────────────────────
    List<Product> findByCategory(String category);
    List<Product> findByOwnerTypeAndOwnerIdAndCategoryAndIsActiveTrue(
            String ownerType, Long ownerId, String category);

    // ── Active ────────────────────────────────────────────────────
    List<Product> findByIsActiveTrue();
}

