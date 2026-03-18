package com.erp.controller;

import com.erp.entity.Expense;
import com.erp.entity.Invoice;
import com.erp.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Global search predicting entities")
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/predict")
    @Operation(summary = "Predictive global search for autocompletion")
    public List<Map<String, String>> predict(
            @RequestParam(required = false) String query,
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return searchService.predict(query, ownerType, ownerId, from, to);
    }

    @GetMapping("/invoices")
    @Operation(summary = "Global search across invoices")
    public Page<Invoice> searchInvoices(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String toType,
            @RequestParam(required = false) Long toId,
            Pageable pageable) {
        return searchService.searchInvoices(query, from, to, toType, toId, pageable);
    }

    @GetMapping("/expenses")
    @Operation(summary = "Global search across expenses")
    public Page<Expense> searchExpenses(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String ownerType,
            @RequestParam(required = false) Long ownerId,
            Pageable pageable) {
        return searchService.searchExpenses(query, from, to, ownerType, ownerId, pageable);
    }
}
