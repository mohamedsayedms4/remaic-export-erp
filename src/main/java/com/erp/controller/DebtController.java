package com.erp.controller;

import com.erp.entity.Debt;
import com.erp.entity.DebtPayment;
import com.erp.service.DebtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/debts")
@RequiredArgsConstructor
@Tag(name = "Debts", description = "Debt management: receivables  and payables  with partial payment support")
public class DebtController {

    private final DebtService debtService;

    @PostMapping
    @Operation(summary = "Create debt record")
    public ResponseEntity<Debt> create(@RequestBody Map<String, Object> body) {
        Object amt = body.get("amount") != null ? body.get("amount") : body.get("originalAmount");
        return ResponseEntity.ok(debtService.create(
                body.get("creditorType") != null ? body.get("creditorType").toString() : null,
                body.get("creditorId") != null ? Long.valueOf(body.get("creditorId").toString()) : null,
                body.get("debtorType") != null ? body.get("debtorType").toString() : null,
                body.get("debtorId") != null ? Long.valueOf(body.get("debtorId").toString()) : null,
                body.get("supplierId") != null ? Long.valueOf(body.get("supplierId").toString()) : null,
                new BigDecimal(amt != null ? amt.toString() : "0"),
                body.get("currency") != null ? body.get("currency").toString() : "EGP",
                body.get("direction") != null ? body.get("direction").toString() : "RECEIVABLE",
                body.get("dueDate") != null && !body.get("dueDate").toString().isEmpty() ? LocalDate.parse(body.get("dueDate").toString()) : null,
                body.get("invoiceId") != null ? Long.valueOf(body.get("invoiceId").toString()) : null,
                body.get("notes") != null ? body.get("notes").toString() : null));
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "Record a payment toward a debt (partial or full)")
    public ResponseEntity<DebtPayment> pay(@PathVariable Long id,
                                            @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(debtService.pay(id,
                new BigDecimal(body.get("amount") != null ? body.get("amount").toString() : "0"),
                body.get("currency") != null ? body.get("currency").toString() : "EGP",
                body.get("paymentMethod") != null ? body.get("paymentMethod").toString() : "CASH",
                body.get("paymentDate") != null && !body.get("paymentDate").toString().isEmpty() ? LocalDate.parse(body.get("paymentDate").toString()) : LocalDate.now(),
                body.get("notes") != null ? body.get("notes").toString() : null));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get debt by ID")
    public ResponseEntity<Debt> getById(@PathVariable Long id) {
        return ResponseEntity.ok(debtService.get(id));
    }

    @GetMapping
    @Operation(summary = "Get all debts in the system")
    public ResponseEntity<Page<Debt>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(debtService.getAll(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}/payments")
    @Operation(summary = "Get all payments for a debt")
    public ResponseEntity<List<DebtPayment>> getPayments(@PathVariable Long id) {
        return ResponseEntity.ok(debtService.getPayments(id));
    }

    @GetMapping("/creditor")
    @Operation(summary = "Get debts by creditor type and ID")
    public ResponseEntity<Page<Debt>> getByCreditor(
            @RequestParam String type, 
            @RequestParam Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(debtService.getByCreditor(type, id, PageRequest.of(page, size)));
    }

    @GetMapping("/debtor")
    @Operation(summary = "Get debts by debtor type and ID")
    public ResponseEntity<Page<Debt>> getByDebtor(
            @RequestParam String type, 
            @RequestParam Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(debtService.getByDebtor(type, id, PageRequest.of(page, size)));
    }

    @GetMapping("/supplier/{supplierId}")
    @Operation(summary = "Get debts by supplier")
    public ResponseEntity<Page<Debt>> getBySupplier(
            @PathVariable Long supplierId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(debtService.getBySupplier(supplierId, PageRequest.of(page, size)));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get debts by status")
    public ResponseEntity<Page<Debt>> getByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(debtService.getByStatus(status, PageRequest.of(page, size)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update debt status (PENDING|PAID|PARTIAL|OVERDUE)")
    public ResponseEntity<String> updateStatus(@PathVariable Long id,
                                               @RequestBody Map<String, Object> body) {
        String status = body.get("status").toString();
        debtService.updateStatus(id, status);
        return ResponseEntity.ok("Debt status updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete debt")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        debtService.delete(id);
        return ResponseEntity.ok("Debt deleted");
    }
}
