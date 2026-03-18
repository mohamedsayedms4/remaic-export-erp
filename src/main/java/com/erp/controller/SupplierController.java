package com.erp.controller;

import com.erp.dto.request.SupplierRequest;
import com.erp.entity.Supplier;
import com.erp.service.SupplierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.util.List;

@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
@Tag(name = "Suppliers", description = "Supplier management — per entity with full account statement")
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    @Operation(summary = "Get all suppliers")
    public ResponseEntity<Page<Supplier>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(supplierService.getAll(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get supplier by ID")
    public ResponseEntity<Supplier> getById(@PathVariable Long id) {
        return ResponseEntity.ok(supplierService.get(id));
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get supplier by code")
    public ResponseEntity<Supplier> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(supplierService.getByCode(code));
    }

    @GetMapping("/by-owner")
    @Operation(summary = "Get suppliers by owner entity (e.g. ownerType=IMPORTER&ownerId=1)")
    public ResponseEntity<Page<Supplier>> getByOwner(
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(supplierService.getByOwner(ownerType, ownerId, PageRequest.of(page, size)));
    }

    @PostMapping
    @Operation(summary = "Create new supplier")
    public ResponseEntity<Supplier> create(@RequestBody SupplierRequest req) {
        return ResponseEntity.ok(supplierService.create(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update supplier")
    public ResponseEntity<Supplier> update(@PathVariable Long id,
                                            @RequestBody SupplierRequest req) {
        return ResponseEntity.ok(supplierService.update(id, req));
    }

    @PatchMapping("/{id}/toggle-active")
    @Operation(summary = "Activate/Deactivate supplier")
    public ResponseEntity<Supplier> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(supplierService.toggleActive(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete supplier")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        supplierService.delete(id);
        return ResponseEntity.ok("Supplier deleted");
    }
}
