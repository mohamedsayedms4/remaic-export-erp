package com.erp.repository;

import com.erp.entity.CheckRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface CheckRecordRepository extends JpaRepository<CheckRecord, Long> {
    List<CheckRecord> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    List<CheckRecord> findBySupplierId(Long supplierId);
    List<CheckRecord> findByCustomerId(Long customerId);
    List<CheckRecord> findByOwnerTypeAndOwnerIdAndDirection(String ownerType, Long ownerId, String direction);
    List<CheckRecord> findByOwnerTypeAndOwnerIdAndStatus(String ownerType, Long ownerId, String status);
    List<CheckRecord> findByDueDateBetween(LocalDate from, LocalDate to);
}
