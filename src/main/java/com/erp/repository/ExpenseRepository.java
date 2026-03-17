package com.erp.repository;

import com.erp.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    List<Expense> findByOwnerTypeAndOwnerIdAndCategory(String ownerType, Long ownerId, String category);
    List<Expense> findBySupplierId(Long supplierId);
    List<Expense> findByExpenseDateBetween(LocalDate from, LocalDate to);
}
