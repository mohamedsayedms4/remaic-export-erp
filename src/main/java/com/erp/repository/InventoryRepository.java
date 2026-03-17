package com.erp.repository;

import com.erp.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductIdAndOwnerTypeAndOwnerId(
            Long productId, String ownerType, Long ownerId);

    List<Inventory> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);

    List<Inventory> findByProductId(Long productId);

    // Low stock alert — items below minimum quantity
    @Query("SELECT i FROM Inventory i WHERE i.ownerType = :ownerType AND i.ownerId = :ownerId AND i.quantity <= i.minQuantity")
    List<Inventory> findLowStock(@Param("ownerType") String ownerType, @Param("ownerId") Long ownerId);
}
