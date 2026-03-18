package com.erp.repository;

import com.erp.entity.Inventory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @EntityGraph(attributePaths = {"product"})
    Optional<Inventory> findById(Long id);

    @EntityGraph(attributePaths = {"product"})
    Optional<Inventory> findByProductIdAndOwnerTypeAndOwnerId(
            Long productId, String ownerType, Long ownerId);

    @EntityGraph(attributePaths = {"product"})
    List<Inventory> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);

    @EntityGraph(attributePaths = {"product"})
    Page<Inventory> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId, Pageable pageable);

    @EntityGraph(attributePaths = {"product"})
    List<Inventory> findByProductId(Long productId);

    @EntityGraph(attributePaths = {"product"})
    Page<Inventory> findByProductId(Long productId, Pageable pageable);

    // Low stock alert — items below minimum quantity
    @EntityGraph(attributePaths = {"product"})
    @Query("SELECT i FROM Inventory i WHERE i.ownerType = :ownerType AND i.ownerId = :ownerId AND i.quantity <= i.minQuantity")
    List<Inventory> findLowStock(@Param("ownerType") String ownerType, @Param("ownerId") Long ownerId);

    @EntityGraph(attributePaths = {"product"})
    @Query("SELECT i FROM Inventory i WHERE i.ownerType = :ownerType AND i.ownerId = :ownerId AND i.quantity <= i.minQuantity")
    Page<Inventory> findLowStock(@Param("ownerType") String ownerType, @Param("ownerId") Long ownerId, Pageable pageable);
}
