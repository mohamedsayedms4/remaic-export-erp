package com.erp.service;

import com.erp.dto.request.SalaryRequest;
import com.erp.entity.Employee;
import com.erp.entity.Salary;
import com.erp.repository.SalaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SalaryService {

    private final SalaryRepository salaryRepository;
    private final EmployeeService employeeService;
    private final TreasuryService treasuryService;

    public Salary processSalary(SalaryRequest req) {
        Employee emp = employeeService.get(req.getEmployeeId());

        // Check if salary for this month/year already exists
        salaryRepository.findByEmployeeIdAndSalaryMonthAndSalaryYear(
                req.getEmployeeId(), req.getSalaryMonth(), req.getSalaryYear()
        ).ifPresent(s -> {
            throw new RuntimeException("Salary already processed for Employee " + emp.getFullName() +
                    " for " + req.getSalaryMonth() + "/" + req.getSalaryYear());
        });

        BigDecimal bonuses = req.getBonuses() != null ? req.getBonuses() : BigDecimal.ZERO;
        BigDecimal deductions = req.getDeductions() != null ? req.getDeductions() : BigDecimal.ZERO;

        BigDecimal netSalary = emp.getBaseSalary().add(bonuses).subtract(deductions);
        if (netSalary.compareTo(BigDecimal.ZERO) < 0) {
            netSalary = BigDecimal.ZERO;
        }

        return salaryRepository.save(Salary.builder()
                .employee(emp)
                .salaryMonth(req.getSalaryMonth())
                .salaryYear(req.getSalaryYear())
                .baseSalary(emp.getBaseSalary())
                .bonuses(bonuses)
                .deductions(deductions)
                .netSalary(netSalary)
                .notes(req.getNotes())
                .build());
    }

    public Salary paySalary(Long salaryId, String paymentMethod, String accountCurrency) {
        Salary salary = get(salaryId);
        if ("PAID".equals(salary.getStatus())) {
            throw new RuntimeException("Salary is already paid.");
        }

        // Auto debit from treasury
        Employee emp = salary.getEmployee();
        treasuryService.record(emp.getOwnerType(), emp.getOwnerId(), accountCurrency,
                "DEBIT", "SALARY",
                salary.getNetSalary(), null, BigDecimal.ONE, // Default to 1 EGP or fetch rate if currency != EGP
                salary.getId(), "SALARY", LocalDate.now(),
                "Salary Payment - " + emp.getFullName() + " for " + salary.getSalaryMonth() + "/" + salary.getSalaryYear());

        salary.setStatus("PAID");
        salary.setPaymentDate(LocalDate.now());
        return salaryRepository.save(salary);
    }

    public List<Salary> getByEmployee(Long employeeId) {
        return salaryRepository.findByEmployeeId(employeeId);
    }

    public List<Salary> getByOwnerAndPeriod(String ownerType, Long ownerId, Integer month, Integer year) {
        return salaryRepository.findByOwnerAndPeriod(ownerType, ownerId, month, year);
    }

    public Salary get(Long id) {
        return salaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salary record not found: " + id));
    }

    public void delete(Long id) {
        salaryRepository.deleteById(id);
    }
}
