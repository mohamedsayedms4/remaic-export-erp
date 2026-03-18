package com.erp.service;

import com.erp.entity.Expense;
import com.erp.repository.ExpenseRepository;
import com.erp.repository.redis.ExpenseRedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseRedisRepository expenseRedisRepository;
    private final TreasuryService treasuryService;
    private final ExchangeRateService exchangeRateService;

    public Expense create(String ownerType, Long ownerId, Long supplierId,
                           String category, String description,
                           BigDecimal amount, String currency,
                           LocalDate date, String notes) {

        BigDecimal exchangeRate = exchangeRateService.getLatestRate(currency, "EGP");
        BigDecimal amountEGP    = amount.multiply(exchangeRate);

        Expense expense = expenseRepository.save(Expense.builder()
                .ownerType(ownerType).ownerId(ownerId)
                .supplierId(supplierId)
                .category(category).description(description)
                .amount(amount).currency(currency)
                .amountEGP(amountEGP).exchangeRate(exchangeRate)
                .expenseDate(date)
                .notes(notes)
                .build());

        // Auto-record treasury debit
        treasuryService.record(ownerType, ownerId, currency,
                "DEBIT", "EXPENSE",
                amount, amountEGP, exchangeRate,
                expense.getId(), "EXPENSE", date, category + ": " + description);

        expenseRedisRepository.save(expense);
        return expense;
    }

    public List<Expense> getByOwner(String ownerType, Long ownerId) {
        return expenseRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }
    public Page<Expense> getByOwner(String ownerType, Long ownerId, Pageable pageable) {
        return expenseRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId, pageable);
    }

    public List<Expense> getByOwnerAndCategory(String ownerType, Long ownerId, String category) {
        return expenseRepository.findByOwnerTypeAndOwnerIdAndCategory(ownerType, ownerId, category);
    }
    public Page<Expense> getByOwnerAndCategory(String ownerType, Long ownerId, String category, Pageable pageable) {
        return expenseRepository.findByOwnerTypeAndOwnerIdAndCategory(ownerType, ownerId, category, pageable);
    }

    public List<Expense> getByDateRange(LocalDate from, LocalDate to) {
        return expenseRepository.findByExpenseDateBetween(from, to);
    }
    public Page<Expense> getByDateRange(LocalDate from, LocalDate to, Pageable pageable) {
        return expenseRepository.findByExpenseDateBetween(from, to, pageable);
    }

    public List<Expense> getBySupplier(Long supplierId) {
        return expenseRepository.findBySupplierId(supplierId);
    }
    public Page<Expense> getBySupplier(Long supplierId, Pageable pageable) {
        return expenseRepository.findBySupplierId(supplierId, pageable);
    }

    public void delete(Long id) {
        expenseRepository.deleteById(id);
        expenseRedisRepository.deleteById(id);
    }

    public Expense get(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found: " + id));
    }
}
