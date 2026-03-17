package com.erp.controller;

import com.erp.dto.request.CustomerRequest;
import com.erp.entity.Customer;
import com.erp.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    @Operation(summary = "Get customers by owner")
    public ResponseEntity<List<Customer>> getByOwner(@RequestParam String ownerType, @RequestParam Long ownerId) {
        return ResponseEntity.ok(customerService.getByOwner(ownerType, ownerId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID")
    public ResponseEntity<Customer> get(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.get(id));
    }
}
