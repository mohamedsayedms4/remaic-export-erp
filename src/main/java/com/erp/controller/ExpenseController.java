package com.erp.controller;

import com.erp.entity.Expense;
import com.erp.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/expenses")
@RequiredArgsConstructor
@Tag(name = "Expenses", description = "Expense tracking with auto treasury debit")
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    @Operation(summary = "Get expenses by owner")
    public ResponseEntity<Page<Expense>> getByOwner(
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(expenseService.getByOwner(ownerType, ownerId, PageRequest.of(page, size)));
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get expenses by date range")
    public ResponseEntity<Page<Expense>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(expenseService.getByDateRange(from, to, PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get expense by ID")
    public ResponseEntity<Expense> getById(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.get(id));
    }

    @PostMapping
    @Operation(summary = "Create expense — auto-debits treasury")
    public ResponseEntity<Expense> create(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(expenseService.create(
                body.get("ownerType").toString(),
                Long.valueOf(body.get("ownerId").toString()),
                body.containsKey("supplierId") ? Long.valueOf(body.get("supplierId").toString()) : null,
                body.get("category").toString(),
                body.containsKey("description") ? body.get("description").toString() : null,
                new BigDecimal(body.get("amount").toString()),
                body.getOrDefault("currency", "EGP").toString(),
                body.containsKey("expenseDate") ? LocalDate.parse(body.get("expenseDate").toString()) : LocalDate.now(),
                body.containsKey("notes") ? body.get("notes").toString() : null));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete expense")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        expenseService.delete(id);
        return ResponseEntity.ok("Expense deleted");
    }
}
