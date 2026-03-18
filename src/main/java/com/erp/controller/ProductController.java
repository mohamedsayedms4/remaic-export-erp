package com.erp.controller;

import com.erp.dto.request.ProductRequest;
import com.erp.entity.Product;
import com.erp.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products",
     description = "Product catalogs — separated by owner: IMPORTER / WAREHOUSE / RETAIL")
public class ProductController {

    private final ProductService productService;

    // ── Read ──────────────────────────────────────────────────────

    @GetMapping
    @Operation(summary = "Get all products (all owners)")
    public ResponseEntity<Page<Product>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getAll(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<Product> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.get(id));
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU (global search)")
    public ResponseEntity<Product> getBySku(@PathVariable String sku) {
        return ResponseEntity.ok(productService.getBySku(sku));
    }

    /**
     * Primary endpoint — get products for a specific entity.
     *
     * Examples:
     *   GET /api/products/owner?ownerType=IMPORTER&ownerId=1
     *   GET /api/products/owner?ownerType=WAREHOUSE&ownerId=2
     *   GET /api/products/owner?ownerType=RETAIL&ownerId=1
     *   GET /api/products/owner?ownerType=IMPORTER&ownerId=1&activeOnly=true
     */
    @GetMapping("/owner")
    @Operation(
        summary = "Get products by owner (IMPORTER / WAREHOUSE / RETAIL)",
        description = "ownerType: IMPORTER | WAREHOUSE | RETAIL — ownerId: entity ID — activeOnly: optional"
    )
    public ResponseEntity<Page<Product>> getByOwner(
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Product> products = activeOnly
                ? productService.getActiveByOwner(ownerType, ownerId, PageRequest.of(page, size))
                : productService.getByOwner(ownerType, ownerId, PageRequest.of(page, size));
        return ResponseEntity.ok(products);
    }

    @GetMapping("/owner/category")
    @Operation(summary = "Get active products by owner and category")
    public ResponseEntity<Page<Product>> getByOwnerAndCategory(
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getByOwnerAndCategory(ownerType, ownerId, category, PageRequest.of(page, size)));
    }

    @GetMapping("/owner/sku")
    @Operation(summary = "Find a product by owner + SKU")
    public ResponseEntity<Product> getByOwnerAndSku(
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam String sku) {
        return ResponseEntity.ok(productService.getByOwnerAndSku(ownerType, ownerId, sku));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get products by category (across all owners)")
    public ResponseEntity<Page<Product>> getByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getByCategory(category, PageRequest.of(page, size)));
    }

    // ── Write ─────────────────────────────────────────────────────

    @PostMapping
    @Operation(
        summary = "Create new product",
        description = "Requires ownerType (IMPORTER/WAREHOUSE/RETAIL) + ownerId. " +
                      "Prices: importPriceEGP, importPriceUSD, importPriceRMB"
    )
    public ResponseEntity<Product> create(@RequestBody ProductRequest req) {
        return ResponseEntity.ok(productService.create(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product details")
    public ResponseEntity<Product> update(@PathVariable Long id,
                                          @RequestBody ProductRequest req) {
        return ResponseEntity.ok(productService.update(id, req));
    }

    @PatchMapping("/{id}/toggle-active")
    @Operation(summary = "Activate / Deactivate product")
    public ResponseEntity<Product> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(productService.toggleActive(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok("Product deleted");
    }

    @PostMapping("/{id}/image")
    @Operation(summary = "Upload product image")
    public ResponseEntity<String> uploadImage(@PathVariable Long id, 
                                             @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        return ResponseEntity.ok(productService.uploadImage(id, file));
    }
}

