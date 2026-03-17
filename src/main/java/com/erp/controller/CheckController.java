package com.erp.controller;

import com.erp.entity.CheckRecord;
import com.erp.service.CheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/checks")
@RequiredArgsConstructor
@Tag(name = "Checks", description = "Check/transfer management with image upload and auto treasury sync")
public class CheckController {

    private final CheckService checkService;

    @GetMapping
    @Operation(summary = "Get all checks, or filter by owner entity")
    public ResponseEntity<List<CheckRecord>> getAllOrByOwner(@RequestParam(required = false) String ownerType,
                                                             @RequestParam(required = false) Long ownerId) {
        if (ownerType != null && ownerId != null) {
            return ResponseEntity.ok(checkService.getByOwner(ownerType, ownerId));
        }
        return ResponseEntity.ok(checkService.getAll());
    }

    @GetMapping("/supplier/{supplierId}")
    @Operation(summary = "Get checks by supplier ID")
    public ResponseEntity<List<CheckRecord>> getBySupplier(@PathVariable Long supplierId) {
        return ResponseEntity.ok(checkService.getBySupplier(supplierId));
    }

    @GetMapping("/due-this-month")
    @Operation(summary = "Get checks due this month")
    public ResponseEntity<List<CheckRecord>> getDueThisMonth() {
        return ResponseEntity.ok(checkService.getDueThisMonth());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get check by ID")
    public ResponseEntity<CheckRecord> getById(@PathVariable Long id) {
        return ResponseEntity.ok(checkService.get(id));
    }

    @PostMapping
    @Operation(summary = "Create check/transfer record")
    public ResponseEntity<CheckRecord> create(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(checkService.create(
                body.get("ownerType").toString(),
                Long.valueOf(body.get("ownerId").toString()),
                body.get("supplierId") != null ? Long.valueOf(body.get("supplierId").toString()) : null,
                body.get("checkNumber") != null ? body.get("checkNumber").toString() : null,
                body.get("direction") != null ? body.get("direction").toString() : "INCOMING",
                new BigDecimal(body.get("amount").toString()),
                body.get("currency") != null ? body.get("currency").toString() : "EGP",
                body.get("issueDate") != null && !body.get("issueDate").toString().isEmpty() ? LocalDate.parse(body.get("issueDate").toString()) : LocalDate.now(),
                body.get("dueDate") != null && !body.get("dueDate").toString().isEmpty() ? LocalDate.parse(body.get("dueDate").toString())   : null,
                body.get("transferNumber") != null ? body.get("transferNumber").toString() : null,
                body.get("companyName") != null ? body.get("companyName").toString() : null,
                body.get("companyCode") != null ? body.get("companyCode").toString() : null,
                body.get("companyPhone") != null ? body.get("companyPhone").toString() : null,
                body.get("notes") != null ? body.get("notes").toString() : null));
    }

    @PostMapping("/{id}/upload-images")
    @Operation(summary = "Upload transfer images for a check")
    public ResponseEntity<CheckRecord> uploadImages(@PathVariable Long id,
                                                     @RequestParam("files") MultipartFile[] files) throws IOException {
        return ResponseEntity.ok(checkService.uploadTransferImages(id, files));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update check status — auto-syncs treasury when COLLECTED")
    public ResponseEntity<CheckRecord> updateStatus(@PathVariable Long id,
                                                     @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(checkService.updateStatus(id, body.get("status")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete check")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        checkService.delete(id);
        return ResponseEntity.ok("Check deleted");
    }
}
