package com.erp.controller;

import com.erp.dto.request.ImporterRequest;
import com.erp.dto.request.WarehouseRequest;
import com.erp.dto.request.RetailStoreRequest;
import com.erp.entity.Importer;
import com.erp.entity.Warehouse;
import com.erp.entity.RetailStore;
import com.erp.service.EntityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Entities", description = "Core entities: Importer, Warehouse, Retail Store")
public class EntityController {

    private final EntityService entityService;

    // ─── IMPORTER ────────────────────────────────────────────────────────

    @GetMapping("/importers")
    @Operation(summary = "Get all importers")
    public ResponseEntity<Page<Importer>> getAllImporters(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(entityService.getAllImporters(PageRequest.of(page, size)));
    }

    @GetMapping("/importers/{id}")
    @Operation(summary = "Get importer by ID")
    public ResponseEntity<Importer> getImporter(@PathVariable Long id) {
        return ResponseEntity.ok(entityService.getImporter(id));
    }

    @PostMapping("/importers")
    @Operation(summary = "Create importer")
    public ResponseEntity<Importer> createImporter(@RequestBody ImporterRequest req) {
        return ResponseEntity.ok(entityService.createImporter(req));
    }

    @PutMapping("/importers/{id}")
    @Operation(summary = "Update importer")
    public ResponseEntity<Importer> updateImporter(@PathVariable Long id,
                                                    @RequestBody ImporterRequest req) {
        return ResponseEntity.ok(entityService.updateImporter(id, req));
    }

    @PatchMapping("/importers/{id}/toggle-active")
    @Operation(summary = "Activate/Deactivate importer")
    public ResponseEntity<Importer> toggleImporter(@PathVariable Long id) {
        return ResponseEntity.ok(entityService.toggleImporterActive(id));
    }

    @DeleteMapping("/importers/{id}")
    @Operation(summary = "Delete importer")
    public ResponseEntity<String> deleteImporter(@PathVariable Long id) {
        entityService.deleteImporter(id);
        return ResponseEntity.ok("Importer deleted");
    }

    // ─── WAREHOUSE ───────────────────────────────────────────────────────

    @GetMapping("/warehouses")
    @Operation(summary = "Get all warehouses")
    public ResponseEntity<Page<Warehouse>> getAllWarehouses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(entityService.getAllWarehouses(PageRequest.of(page, size)));
    }

    @GetMapping("/warehouses/{id}")
    @Operation(summary = "Get warehouse by ID")
    public ResponseEntity<Warehouse> getWarehouse(@PathVariable Long id) {
        return ResponseEntity.ok(entityService.getWarehouse(id));
    }

    @PostMapping("/warehouses")
    @Operation(summary = "Create warehouse")
    public ResponseEntity<Warehouse> createWarehouse(@RequestBody WarehouseRequest req) {
        return ResponseEntity.ok(entityService.createWarehouse(req));
    }

    @PutMapping("/warehouses/{id}")
    @Operation(summary = "Update warehouse")
    public ResponseEntity<Warehouse> updateWarehouse(@PathVariable Long id,
                                                      @RequestBody WarehouseRequest req) {
        return ResponseEntity.ok(entityService.updateWarehouse(id, req));
    }

    @PatchMapping("/warehouses/{id}/toggle-active")
    @Operation(summary = "Activate/Deactivate warehouse")
    public ResponseEntity<Warehouse> toggleWarehouse(@PathVariable Long id) {
        return ResponseEntity.ok(entityService.toggleWarehouseActive(id));
    }

    @DeleteMapping("/warehouses/{id}")
    @Operation(summary = "Delete warehouse")
    public ResponseEntity<String> deleteWarehouse(@PathVariable Long id) {
        entityService.deleteWarehouse(id);
        return ResponseEntity.ok("Warehouse deleted");
    }

    // ─── RETAIL STORE ────────────────────────────────────────────────────

    @GetMapping("/retail-stores")
    @Operation(summary = "Get all retail stores")
    public ResponseEntity<Page<RetailStore>> getAllRetailStores(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(entityService.getAllRetailStores(PageRequest.of(page, size)));
    }

    @GetMapping("/retail-stores/{id}")
    @Operation(summary = "Get retail store by ID")
    public ResponseEntity<RetailStore> getRetailStore(@PathVariable Long id) {
        return ResponseEntity.ok(entityService.getRetailStore(id));
    }

    @PostMapping("/retail-stores")
    @Operation(summary = "Create retail store")
    public ResponseEntity<RetailStore> createRetailStore(@RequestBody RetailStoreRequest req) {
        return ResponseEntity.ok(entityService.createRetailStore(req));
    }

    @PutMapping("/retail-stores/{id}")
    @Operation(summary = "Update retail store")
    public ResponseEntity<RetailStore> updateRetailStore(@PathVariable Long id,
                                                          @RequestBody RetailStoreRequest req) {
        return ResponseEntity.ok(entityService.updateRetailStore(id, req));
    }

    @PatchMapping("/retail-stores/{id}/toggle-active")
    @Operation(summary = "Activate/Deactivate retail store")
    public ResponseEntity<RetailStore> toggleRetailStore(@PathVariable Long id) {
        return ResponseEntity.ok(entityService.toggleRetailStoreActive(id));
    }

    @DeleteMapping("/retail-stores/{id}")
    @Operation(summary = "Delete retail store")
    public ResponseEntity<String> deleteRetailStore(@PathVariable Long id) {
        entityService.deleteRetailStore(id);
        return ResponseEntity.ok("Retail store deleted");
    }
}
