package com.erp.controller;

import com.erp.dto.response.AccountStatementResponse;
import com.erp.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Comprehensive Account Statements and Financial Reports")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/statements/supplier/{supplierId}")
    @Operation(summary = "Get full account statement for a supplier")
    public ResponseEntity<AccountStatementResponse> getSupplierStatement(
            @PathVariable Long supplierId,
            @RequestParam(defaultValue = "EGP") String currency,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        return ResponseEntity.ok(reportService.getSupplierStatement(supplierId, currency, from, to));
    }

    @GetMapping("/statements/customer/{customerId}")
    @Operation(summary = "Get full account statement for a customer")
    public ResponseEntity<AccountStatementResponse> getCustomerStatement(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "EGP") String currency,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        return ResponseEntity.ok(reportService.getCustomerStatement(customerId, currency, from, to));
    }

    @GetMapping("/quick-balance/supplier/{supplierId}")
    @Operation(summary = "Get current balance for a supplier in a specific currency")
    public ResponseEntity<java.math.BigDecimal> getQuickSupplierBalance(
            @PathVariable Long supplierId,
            @RequestParam(defaultValue = "EGP") String currency) {
        return ResponseEntity.ok(reportService.getQuickSupplierBalance(supplierId, currency));
    }

    @GetMapping("/quick-balance/customer/{customerId}")
    @Operation(summary = "Get current balance for a customer in a specific currency")
    public ResponseEntity<java.math.BigDecimal> getQuickCustomerBalance(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "EGP") String currency) {
        return ResponseEntity.ok(reportService.getQuickCustomerBalance(customerId, currency));
    }

    @GetMapping("/treasury-summary")
    @Operation(summary = "Get total available cash balances across all currencies")
    public ResponseEntity<java.util.List<com.erp.entity.MasterTreasury>> getTreasurySummary() {
        return ResponseEntity.ok(reportService.getTreasuryBalancesSummary());
    }
}
