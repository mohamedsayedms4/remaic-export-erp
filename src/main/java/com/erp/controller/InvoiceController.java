package com.erp.controller;

import com.erp.entity.Invoice;
import com.erp.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoices", description = "Multi-currency invoices with auto inventory and treasury sync")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    @Operation(summary = "Get all invoices")
    public ResponseEntity<List<Invoice>> getAll() {
        return ResponseEntity.ok(invoiceService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get invoice by ID")
    public ResponseEntity<Invoice> getById(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.get(id));
    }

    @GetMapping("/supplier/{supplierId}")
    @Operation(summary = "Get invoices by supplier")
    public ResponseEntity<List<Invoice>> getBySupplier(@PathVariable Long supplierId) {
        return ResponseEntity.ok(invoiceService.getBySupplier(supplierId));
    }

    @GetMapping("/from")
    @Operation(summary = "Get invoices by sender entity")
    public ResponseEntity<List<Invoice>> getByFrom(@RequestParam String fromType,
                                                    @RequestParam Long fromId) {
        return ResponseEntity.ok(invoiceService.getByFromEntity(fromType, fromId));
    }

    @GetMapping("/to")
    @Operation(summary = "Get invoices by recipient entity")
    public ResponseEntity<List<Invoice>> getByTo(@RequestParam String toType,
                                                  @RequestParam Long toId) {
        return ResponseEntity.ok(invoiceService.getByToEntity(toType, toId));
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get invoices within a date range")
    public ResponseEntity<List<Invoice>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(invoiceService.getByDateRange(from, to));
    }

    @PostMapping
    @Operation(summary = "Create invoice with items, multi-currency, auto inventory + treasury")
    public ResponseEntity<Invoice> create(@RequestBody Map<String, Object> body) {
        String invoiceNumber = body.get("invoiceNumber") != null ? body.get("invoiceNumber").toString() : "INV-" + System.currentTimeMillis();
        Object dateObj = body.get("invoiceDate");
        LocalDate date = dateObj != null ? LocalDate.parse(dateObj.toString()) : LocalDate.now();

        Object typeObj = body.get("type");
        if (typeObj == null) throw new IllegalArgumentException("Invoice type is required. Found: " + body);
        String type = typeObj.toString();

        String fromType     = body.get("fromType") != null ? body.get("fromType").toString() : null;
        Long   fromId       = body.get("fromId") != null ? Long.valueOf(body.get("fromId").toString()) : null;
        String toType       = body.get("toType") != null ? body.get("toType").toString() : null;
        Long   toId         = body.get("toId") != null ? Long.valueOf(body.get("toId").toString()) : null;
        Long   supplierId   = body.get("supplierId") != null ? Long.valueOf(body.get("supplierId").toString()) : null;
        Long   customerId   = body.get("customerId") != null ? Long.valueOf(body.get("customerId").toString()) : null;

        String currency     = body.get("currency") != null ? body.get("currency").toString() : "EGP";
        String paymentMethod = body.get("paymentMethod") != null ? body.get("paymentMethod").toString() : "CASH";
        String notes        = body.get("notes") != null ? body.get("notes").toString() : null;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");

        return ResponseEntity.ok(invoiceService.create(
                invoiceNumber, date, type,
                fromType, fromId, toType, toId, supplierId, customerId,
                currency, paymentMethod, notes, items));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update invoice status (PENDING|PAID|PARTIAL|CANCELLED)")
    public ResponseEntity<Invoice> updateStatus(@PathVariable Long id,
                                                 @RequestBody Map<String, Object> body) {
        String status = body.get("status").toString();
        BigDecimal paidAmount = body.containsKey("paidAmount") ? new BigDecimal(body.get("paidAmount").toString()) : null;
        return ResponseEntity.ok(invoiceService.updateStatus(id, status, paidAmount));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an invoice")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        invoiceService.delete(id);
        return ResponseEntity.ok("Invoice deleted");
    }
}
