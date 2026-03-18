package com.erp.service;

import com.erp.dto.request.EmployeeRequest;
import com.erp.entity.Employee;
import com.erp.repository.EmployeeRepository;
import com.erp.repository.redis.EmployeeRedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeRedisRepository employeeRedisRepository;

    public Employee create(EmployeeRequest req) {
        Employee emp = employeeRepository.save(Employee.builder()
                .fullName(req.getFullName())
                .phone(req.getPhone())
                .email(req.getEmail())
                .address(req.getAddress())
                .nationalId(req.getNationalId())
                .ownerType(req.getOwnerType())
                .ownerId(req.getOwnerId())
                .position(req.getPosition())
                .department(req.getDepartment())
                .hireDate(req.getHireDate() != null ? req.getHireDate() : LocalDate.now())
                .baseSalary(req.getBaseSalary())
                .notes(req.getNotes())
                .build());
        employeeRedisRepository.save(emp);
        return emp;
    }

    public Employee update(Long id, EmployeeRequest req) {
        Employee emp = get(id);
        emp.setFullName(req.getFullName());
        emp.setPhone(req.getPhone());
        emp.setEmail(req.getEmail());
        emp.setAddress(req.getAddress());
        emp.setNationalId(req.getNationalId());
        emp.setPosition(req.getPosition());
        emp.setDepartment(req.getDepartment());
        emp.setBaseSalary(req.getBaseSalary());
        emp.setNotes(req.getNotes());
        return employeeRepository.save(emp);
    }

    public Employee toggleActive(Long id) {
        Employee emp = get(id);
        emp.setIsActive(!emp.getIsActive());
        Employee saved = employeeRepository.save(emp);
        employeeRedisRepository.save(saved);
        return saved;
    }

    public List<Employee> getByOwner(String ownerType, Long ownerId) {
        return employeeRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }
    public Page<Employee> getByOwner(String ownerType, Long ownerId, Pageable pageable) {
        return employeeRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId, pageable);
    }

    public List<Employee> getActiveByOwner(String ownerType, Long ownerId) {
        return employeeRepository.findByOwnerTypeAndOwnerIdAndIsActiveTrue(ownerType, ownerId);
    }
    public Page<Employee> getActiveByOwner(String ownerType, Long ownerId, Pageable pageable) {
        return employeeRepository.findByOwnerTypeAndOwnerIdAndIsActiveTrue(ownerType, ownerId, pageable);
    }

    public List<Employee> getAll() {
        return employeeRepository.findAll();
    }
    public Page<Employee> getAll(Pageable pageable) {
        return employeeRepository.findAll(pageable);
    }

    public Employee get(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + id));
    }

    public void delete(Long id) {
        employeeRepository.deleteById(id);
        employeeRedisRepository.deleteById(id);
    }
}
