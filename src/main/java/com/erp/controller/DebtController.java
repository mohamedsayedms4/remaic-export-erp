package com.erp.controller;

import com.erp.entity.Debt;
import com.erp.entity.DebtPayment;
import com.erp.service.DebtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<List<Debt>> getAll() {
        return ResponseEntity.ok(debtService.getAll());
    }

    @GetMapping("/{id}/payments")
    @Operation(summary = "Get all payments for a debt")
    public ResponseEntity<List<DebtPayment>> getPayments(@PathVariable Long id) {
        return ResponseEntity.ok(debtService.getPayments(id));
    }

    @GetMapping("/creditor")
    @Operation(summary = "Get debts by creditor type and ID")
    public ResponseEntity<List<Debt>> getByCreditor(@RequestParam String type, @RequestParam Long id) {
        return ResponseEntity.ok(debtService.getByCreditor(type, id));
    }

    @GetMapping("/debtor")
    @Operation(summary = "Get debts by debtor type and ID")
    public ResponseEntity<List<Debt>> getByDebtor(@RequestParam String type, @RequestParam Long id) {
        return ResponseEntity.ok(debtService.getByDebtor(type, id));
    }

    @GetMapping("/supplier/{supplierId}")
    @Operation(summary = "Get debts by supplier")
    public ResponseEntity<List<Debt>> getBySupplier(@PathVariable Long supplierId) {
        return ResponseEntity.ok(debtService.getBySupplier(supplierId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get debts by status")
    public ResponseEntity<List<Debt>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(debtService.getByStatus(status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete debt")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        debtService.delete(id);
        return ResponseEntity.ok("Debt deleted");
    }
}
