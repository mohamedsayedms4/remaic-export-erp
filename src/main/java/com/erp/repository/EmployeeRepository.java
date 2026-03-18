package com.erp.repository;

import com.erp.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    Page<Employee> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId, Pageable pageable);
    
    List<Employee> findByOwnerTypeAndOwnerIdAndIsActiveTrue(String ownerType, Long ownerId);
    Page<Employee> findByOwnerTypeAndOwnerIdAndIsActiveTrue(String ownerType, Long ownerId, Pageable pageable);
    List<Employee> findByIsActiveTrue();
}
