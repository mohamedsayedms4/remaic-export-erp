package com.erp.controller;

import com.erp.dto.request.SalaryRequest;
import com.erp.entity.Salary;
import com.erp.service.SalaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/salaries")
@RequiredArgsConstructor
@Tag(name = "Salaries", description = "Employee salary processing and payment")
public class SalaryController {

    private final SalaryService salaryService;

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Get salaries by employee ID")
    public ResponseEntity<List<Salary>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(salaryService.getByEmployee(employeeId));
    }

    @GetMapping("/owner")
    @Operation(summary = "Get salaries for a specific month/year per entity")
    public ResponseEntity<List<Salary>> getByOwnerAndPeriod(@RequestParam String ownerType,
                                                             @RequestParam Long ownerId,
                                                             @RequestParam Integer month,
                                                             @RequestParam Integer year) {
        return ResponseEntity.ok(salaryService.getByOwnerAndPeriod(ownerType, ownerId, month, year));
    }

    @PostMapping("/process")
    @Operation(summary = "Process a new salary record for an employee")
    public ResponseEntity<Salary> process(@RequestBody SalaryRequest req) {
        return ResponseEntity.ok(salaryService.processSalary(req));
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "Pay an existing salary — auto debits treasury")
    public ResponseEntity<Salary> pay(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(salaryService.paySalary(id,
                body.getOrDefault("paymentMethod", "CASH"),
                body.getOrDefault("currency", "EGP")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete salary record")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        salaryService.delete(id);
        return ResponseEntity.ok("Salary record deleted");
    }
}
