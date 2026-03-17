package com.erp.repository;

import com.erp.entity.Treasury;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TreasuryRepository extends JpaRepository<Treasury, Long> {
    Optional<Treasury> findByOwnerTypeAndOwnerIdAndCurrency(String ownerType, Long ownerId, String currency);
    List<Treasury> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
}
