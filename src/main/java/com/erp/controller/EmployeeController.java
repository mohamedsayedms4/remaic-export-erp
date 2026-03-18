package com.erp.controller;

import com.erp.dto.request.EmployeeRequest;
import com.erp.entity.Employee;
import com.erp.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "HR Employee Management per entity")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "Get all employees")
    public ResponseEntity<Page<Employee>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(employeeService.getAll(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID")
    public ResponseEntity<Employee> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.get(id));
    }

    @GetMapping("/owner")
    @Operation(summary = "Get all employees for an entity (ownerType=IMPORTER&ownerId=1)")
    public ResponseEntity<Page<Employee>> getByOwner(
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(employeeService.getByOwner(ownerType, ownerId, PageRequest.of(page, size)));
    }

    @GetMapping("/owner/active")
    @Operation(summary = "Get active employees for an entity")
    public ResponseEntity<Page<Employee>> getActiveByOwner(
            @RequestParam String ownerType,
            @RequestParam Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(employeeService.getActiveByOwner(ownerType, ownerId, PageRequest.of(page, size)));
    }

    @PostMapping
    @Operation(summary = "Add an employee")
    public ResponseEntity<Employee> create(@RequestBody EmployeeRequest req) {
        return ResponseEntity.ok(employeeService.create(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update employee info")
    public ResponseEntity<Employee> update(@PathVariable Long id, @RequestBody EmployeeRequest req) {
        return ResponseEntity.ok(employeeService.update(id, req));
    }

    @PatchMapping("/{id}/toggle-active")
    @Operation(summary = "Activate or Deactivate employee")
    public ResponseEntity<Employee> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.toggleActive(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.ok("Employee deleted");
    }
}
