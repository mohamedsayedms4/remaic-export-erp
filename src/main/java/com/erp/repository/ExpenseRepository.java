package com.erp.repository;

import com.erp.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    Page<Expense> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId, Pageable pageable);
    
    List<Expense> findByOwnerTypeAndOwnerIdAndCategory(String ownerType, Long ownerId, String category);
    Page<Expense> findByOwnerTypeAndOwnerIdAndCategory(String ownerType, Long ownerId, String category, Pageable pageable);
    
    List<Expense> findBySupplierId(Long supplierId);
    Page<Expense> findBySupplierId(Long supplierId, Pageable pageable);
    
    List<Expense> findByExpenseDateBetween(LocalDate from, LocalDate to);
    Page<Expense> findByExpenseDateBetween(LocalDate from, LocalDate to, Pageable pageable);
}
