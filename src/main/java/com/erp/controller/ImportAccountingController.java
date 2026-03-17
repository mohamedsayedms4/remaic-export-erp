package com.erp.controller;

import com.erp.dto.response.CurrentRatesResponse;
import com.erp.dto.response.ImportAccountingSummary;
import com.erp.service.ExchangeRateService;
import com.erp.service.ImportAccountingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Import Accounting Controller
 * Provides accounting summaries for IMPORT invoices in all 3 currencies:
 *   EGP (جنيه) / USD (دولار) / RMB (ريمبي)
 *
 * Endpoints:
 *   GET /api/import-accounting/invoice/{id}          → single invoice breakdown
 *   GET /api/import-accounting/report                → full importer report
 *   GET /api/import-accounting/rates                 → current exchange rates
 */
@RestController
@RequestMapping("/api/v1/import-accounting")
@RequiredArgsConstructor
@Tag(name = "Import Accounting",
     description = "Importer accounting — Import invoices in Egyptian pounds, US dollars, and RMB")
public class ImportAccountingController {

    private final ImportAccountingService importAccountingService;
    private final ExchangeRateService exchangeRateService;

    // ── Current Rates ─────────────────────────────────────────────

    @GetMapping("/rates")
    @Operation(
        summary = "Get current exchange rates (EGP / USD / RMB)",
        description = "Returns the latest manually-entered rates used for new invoices"
    )
    public ResponseEntity<CurrentRatesResponse> getCurrentRates() {
        return ResponseEntity.ok(exchangeRateService.getCurrentRates());
    }

    // ── Single Invoice ─────────────────────────────────────────────

    @GetMapping("/invoice/{id}")
    @Operation(
        summary = "Get accounting summary for a single import invoice",
        description = "Shows amounts in EGP, USD, and RMB using the rate frozen at invoice creation"
    )
    public ResponseEntity<ImportAccountingSummary> getInvoiceSummary(@PathVariable Long id) {
        return ResponseEntity.ok(importAccountingService.getInvoiceSummary(id));
    }

    // ── Importer Report ───────────────────────────────────────────

    @GetMapping("/report")
    @Operation(
        summary = "Get all IMPORT invoices for an importer with full currency breakdown",
        description = "Filter by date range. Example: /report?importerId=1&from=2026-01-01&to=2026-03-31"
    )
    public ResponseEntity<List<ImportAccountingSummary>> getReport(
            @RequestParam Long importerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(importAccountingService.getImportReport(importerId, from, to));
    }
}
