package com.erp.repository;

import com.erp.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    Page<Supplier> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId, Pageable pageable);
    
    List<Supplier> findByOwnerTypeAndOwnerIdAndIsActiveTrue(String ownerType, Long ownerId);
    Page<Supplier> findByOwnerTypeAndOwnerIdAndIsActiveTrue(String ownerType, Long ownerId, Pageable pageable);
    Optional<Supplier> findByCode(String code);
    boolean existsByCode(String code);
}
