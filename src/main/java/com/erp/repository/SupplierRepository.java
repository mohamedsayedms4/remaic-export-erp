package com.erp.repository;

import com.erp.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    List<Supplier> findByOwnerTypeAndOwnerIdAndIsActiveTrue(String ownerType, Long ownerId);
    Optional<Supplier> findByCode(String code);
    boolean existsByCode(String code);
}
