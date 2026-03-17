package com.erp.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.Id;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Employee — linked to a specific entity (Importer/Warehouse/Retail).
 */
@Entity
@Table(name = "employees")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@RedisHash("Employee")
public class Employee {

    @Id
    @jakarta.persistence.Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(length = 30)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(length = 250)
    private String address;

    @Column(length = 50)
    private String nationalId;

    // "IMPORTER", "WAREHOUSE", "RETAIL"
    @Column(nullable = false, length = 50)
    @Indexed
    private String ownerType;

    @Column(nullable = false)
    @Indexed
    private Long ownerId;

    @Column(length = 100)
    private String position;  // "مدير", "محاسب", "عامل", etc.

    // Department within entity
    @Column(length = 100)
    private String department;

    @Column(nullable = false)
    private LocalDate hireDate;

    // Base monthly salary in EGP
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal baseSalary;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(length = 500)
    private String notes;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
