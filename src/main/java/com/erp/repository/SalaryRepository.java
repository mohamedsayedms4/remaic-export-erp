package com.erp.repository;

import com.erp.entity.Salary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SalaryRepository extends JpaRepository<Salary, Long> {
    List<Salary> findByEmployeeId(Long employeeId);
    List<Salary> findBySalaryMonthAndSalaryYear(Integer month, Integer year);
    Optional<Salary> findByEmployeeIdAndSalaryMonthAndSalaryYear(Long employeeId, Integer month, Integer year);

    @Query("SELECT s FROM Salary s WHERE s.employee.ownerType = :ownerType AND s.employee.ownerId = :ownerId AND s.salaryMonth = :month AND s.salaryYear = :year")
    List<Salary> findByOwnerAndPeriod(@Param("ownerType") String ownerType,
                                       @Param("ownerId") Long ownerId,
                                       @Param("month") Integer month,
                                       @Param("year") Integer year);

    @Query("SELECT s FROM Salary s WHERE s.employee.ownerType = :ownerType AND s.employee.ownerId = :ownerId")
    List<Salary> findByOwner(@Param("ownerType") String ownerType, @Param("ownerId") Long ownerId);
}
