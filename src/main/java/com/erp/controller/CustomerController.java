package com.erp.controller;

import com.erp.dto.request.CustomerRequest;
import com.erp.entity.Customer;
import com.erp.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer", description = "Customer management API")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @Operation(summary = "Create a customer")
    public ResponseEntity<Customer> create(@RequestBody CustomerRequest req) {
        return ResponseEntity.ok(customerService.create(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a customer")
    public ResponseEntity<Customer> update(@PathVariable Long id, @RequestBody CustomerRequest req) {
        return ResponseEntity.ok(customerService.update(id, req));
    }

    @PatchMapping("/{id}/toggle-active")
    @Operation(summary = "Toggle customer active status")
    public ResponseEntity<Customer> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.toggleActive(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete customer")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get customers by owner or get all")
    public ResponseEntity<Page<Customer>> getCustomers(
            @RequestParam(required = false) String ownerType, 
            @RequestParam(required = false) Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (ownerType == null || ownerId == null) {
            return ResponseEntity.ok(customerService.getAll(PageRequest.of(page, size)));
        }
        return ResponseEntity.ok(customerService.getByOwner(ownerType, ownerId, PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID")
    public ResponseEntity<Customer> get(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.get(id));
    }
}
