package com.erp.repository;

import com.erp.entity.CheckRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;

public interface CheckRecordRepository extends JpaRepository<CheckRecord, Long> {
    @EntityGraph(attributePaths = {"images"})
    List<CheckRecord> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);

    @EntityGraph(attributePaths = {"images"})
    Page<CheckRecord> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId, Pageable pageable);

    @EntityGraph(attributePaths = {"images"})
    List<CheckRecord> findBySupplierId(Long supplierId);

    @EntityGraph(attributePaths = {"images"})
    Page<CheckRecord> findBySupplierId(Long supplierId, Pageable pageable);

    @EntityGraph(attributePaths = {"images"})
    List<CheckRecord> findByCustomerId(Long customerId);

    @EntityGraph(attributePaths = {"images"})
    List<CheckRecord> findByOwnerTypeAndOwnerIdAndDirection(String ownerType, Long ownerId, String direction);

    @EntityGraph(attributePaths = {"images"})
    List<CheckRecord> findByOwnerTypeAndOwnerIdAndStatus(String ownerType, Long ownerId, String status);

    @EntityGraph(attributePaths = {"images"})
    List<CheckRecord> findByDueDateBetween(LocalDate from, LocalDate to);

    @EntityGraph(attributePaths = {"images"})
    Page<CheckRecord> findByDueDateBetween(LocalDate from, LocalDate to, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"images"})
    List<CheckRecord> findAll();

    @EntityGraph(attributePaths = {"images"})
    Page<CheckRecord> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"images"})
    java.util.Optional<CheckRecord> findById(Long id);
}
