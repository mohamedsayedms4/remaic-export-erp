package com.erp.controller;

import com.erp.dto.request.InventoryRequest;
import com.erp.entity.Inventory;
import com.erp.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Inventory management per entity with stock transfers and low-stock alerts")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/owner")
    @Operation(summary = "Get inventory for an entity (ownerType=IMPORTER&ownerId=1)")
    public ResponseEntity<Page<Map<String, Object>>> getByOwner(
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(inventoryService.getByOwner(ownerType, ownerId, PageRequest.of(page, size)).map(this::mapInventory));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get all inventory records for a product")
    public ResponseEntity<Page<Map<String, Object>>> getByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(inventoryService.getByProduct(productId, PageRequest.of(page, size)).map(this::mapInventory));
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low-stock items for an entity (ownerType=WAREHOUSE&ownerId=1)")
    public ResponseEntity<Page<Map<String, Object>>> getLowStock(
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(inventoryService.getLowStock(ownerType, ownerId, PageRequest.of(page, size)).map(this::mapInventory));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get inventory record by ID")
    public ResponseEntity<Inventory> getById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.get(id));
    }

    @PostMapping
    @Operation(summary = "Add or update inventory record")
    public ResponseEntity<Inventory> addOrUpdate(@RequestBody InventoryRequest req) {
        return ResponseEntity.ok(inventoryService.addOrUpdate(req));
    }

    @PatchMapping("/{id}/adjust")
    @Operation(summary = "Adjust stock quantity (positive=add, negative=deduct)")
    public ResponseEntity<Inventory> adjust(@PathVariable Long id,
                                             @RequestBody Map<String, Integer> body) {
        int delta = body.get("delta");
        return ResponseEntity.ok(inventoryService.adjustQuantity(id, delta));
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer stock from one entity inventory to another")
    public ResponseEntity<String> transfer(@RequestBody Map<String, Object> body) {
        Long fromId   = Long.valueOf(body.get("fromInventoryId").toString());
        Long toId     = Long.valueOf(body.get("toInventoryId").toString());
        int  quantity = Integer.parseInt(body.get("quantity").toString());
        inventoryService.transfer(fromId, toId, quantity);
        return ResponseEntity.ok("Transfer completed");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete inventory record")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        inventoryService.delete(id);
        return ResponseEntity.ok("Inventory record deleted");
    }

    private Map<String, Object> mapInventory(Inventory inv) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", inv.getId());
        map.put("ownerType", inv.getOwnerType());
        map.put("ownerId", inv.getOwnerId());
        map.put("quantity", inv.getQuantity());
        map.put("minQuantity", inv.getMinQuantity());
        map.put("sellingPrice", inv.getSellingPrice());
        map.put("notes", inv.getNotes());
        map.put("createdAt", inv.getCreatedAt());
        map.put("updatedAt", inv.getUpdatedAt());

        if (inv.getProduct() != null) {
            Map<String, Object> productMap = new HashMap<>();
            productMap.put("id", inv.getProduct().getId());
            productMap.put("name", inv.getProduct().getName());
            productMap.put("sku", inv.getProduct().getSku());
            productMap.put("category", inv.getProduct().getCategory());
            productMap.put("primaryCurrency", inv.getProduct().getPrimaryCurrency());
            productMap.put("unit", inv.getProduct().getUnit());
            map.put("product", productMap);
        } else {
            map.put("product", null);
        }
        return map;
    }
}
