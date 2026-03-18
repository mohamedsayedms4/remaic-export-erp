package com.erp.controller;

import com.erp.entity.*;
import com.erp.service.TreasuryService;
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
@RequestMapping("/api/v1/treasury")
@RequiredArgsConstructor
@Tag(name = "Treasury", description = "Master + sub-treasury with full transaction ledger")
public class TreasuryController {

    private final TreasuryService treasuryService;

    @GetMapping("/master")
    @Operation(summary = "Get all master treasuries")
    public ResponseEntity<List<MasterTreasury>> getMasterTreasuries() {
        return ResponseEntity.ok(treasuryService.getAllMasterTreasuries());
    }

    @GetMapping("/owner")
    @Operation(summary = "Get sub-treasuries for an entity (ownerType=IMPORTER&ownerId=1)")
    public ResponseEntity<List<Treasury>> getByOwner(@RequestParam String ownerType,
                                                      @RequestParam Long ownerId) {
        return ResponseEntity.ok(treasuryService.getByOwner(ownerType, ownerId));
    }

    @PostMapping("/deposit")
    @Operation(summary = "Deposit into a sub-treasury")
    public ResponseEntity<TreasuryTransaction> deposit(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(treasuryService.record(
                body.get("ownerType").toString(), Long.valueOf(body.get("ownerId").toString()),
                body.get("currency").toString(), "CREDIT", "MANUAL",
                new BigDecimal(body.get("amount").toString()),
                body.containsKey("amountEGP") ? new BigDecimal(body.get("amountEGP").toString()) : null,
                null, null, "MANUAL",
                LocalDate.now(), body.containsKey("notes") ? body.get("notes").toString() : null));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw from a sub-treasury")
    public ResponseEntity<TreasuryTransaction> withdraw(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(treasuryService.record(
                body.get("ownerType").toString(), Long.valueOf(body.get("ownerId").toString()),
                body.get("currency").toString(), "DEBIT", "MANUAL",
                new BigDecimal(body.get("amount").toString()),
                body.containsKey("amountEGP") ? new BigDecimal(body.get("amountEGP").toString()) : null,
                null, null, "MANUAL",
                LocalDate.now(), body.containsKey("notes") ? body.get("notes").toString() : null));
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer funds between two entity treasuries")
    public ResponseEntity<String> transfer(@RequestBody Map<String, Object> body) {
        treasuryService.transfer(
                body.get("fromType").toString(), Long.valueOf(body.get("fromId").toString()),
                body.get("toType").toString(),   Long.valueOf(body.get("toId").toString()),
                body.get("currency").toString(),
                new BigDecimal(body.get("amount").toString()),
                body.containsKey("amountEGP") ? new BigDecimal(body.get("amountEGP").toString()) : null,
                null,
                body.containsKey("notes") ? body.get("notes").toString() : null);
        return ResponseEntity.ok("Transfer completed");
    }

    @PostMapping("/exchange")
    @Operation(summary = "Perform currency exchange (e.g. sell USD, buy EGP) using treasury IDs")
    public ResponseEntity<String> exchange(@RequestBody Map<String, Object> body) {
        Long fromTreasuryId = Long.valueOf(body.get("fromTreasuryId").toString());
        Long toTreasuryId = Long.valueOf(body.get("toTreasuryId").toString());
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        BigDecimal exchangeRate = new BigDecimal(body.get("exchangeRate").toString());
        String notes = body.containsKey("notes") && body.get("notes") != null ? body.get("notes").toString() : null;

        treasuryService.currencyExchangeByTreasuryIds(fromTreasuryId, toTreasuryId, amount, exchangeRate, notes);
        
        return ResponseEntity.ok("Exchange completed");
    }

    @GetMapping("/{treasuryId}/statement")
    @Operation(summary = "Get sub-treasury statement (with optional date range)")
    public ResponseEntity<Page<TreasuryTransaction>> getStatement(
            @PathVariable Long treasuryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(treasuryService.getStatement(treasuryId, from, to, PageRequest.of(page, size)));
    }

    @GetMapping("/master/{masterId}/statement")
    @Operation(summary = "Get master treasury statement")
    public ResponseEntity<Page<TreasuryTransaction>> getMasterStatement(
            @PathVariable Long masterId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(treasuryService.getMasterStatement(masterId, PageRequest.of(page, size)));
    }
}
