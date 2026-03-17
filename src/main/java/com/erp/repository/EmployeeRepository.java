package com.erp.repository;

import com.erp.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    List<Employee> findByOwnerTypeAndOwnerIdAndIsActiveTrue(String ownerType, Long ownerId);
    List<Employee> findByIsActiveTrue();
}
