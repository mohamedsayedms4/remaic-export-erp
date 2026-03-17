package com.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Monthly salary record for an employee.
 * net = baseSalary + bonuses - deductions
 */
@Entity
@Table(name = "salaries",
       uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "salary_month", "salary_year"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Salary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private Integer salaryMonth; // 1-12

    @Column(nullable = false)
    private Integer salaryYear;  // e.g. 2025

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal baseSalary;

    // حوافز
    @Column(precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal bonuses = BigDecimal.ZERO;

    // خصومات
    @Column(precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal deductions = BigDecimal.ZERO;

    // صافي = base + bonuses - deductions
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal netSalary;

    // PENDING | PAID
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";

    private LocalDate paymentDate;

    @Column(length = 500)
    private String notes;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
