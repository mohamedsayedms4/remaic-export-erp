package com.erp.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.Id;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "expenses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@RedisHash("Expense")
public class Expense {

    @Id
    @jakarta.persistence.Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // "IMPORTER", "WAREHOUSE", "RETAIL"
    @Column(nullable = false, length = 50)
    @Indexed
    private String ownerType;

    @Column(nullable = false)
    @Indexed
    private Long ownerId;

    // Optional — linked to a supplier
    private Long supplierId;

    // e.g. "إيجار", "مرافق", "شحن", "مرتبات", "متفرقات"
    @Column(nullable = false, length = 100)
    private String category;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal amount;

    // EGP | USD | INR
    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "EGP";

    @Column(precision = 15, scale = 2)
    private BigDecimal amountEGP;

    @Column(precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Column(nullable = false)
    @Indexed
    private LocalDate expenseDate;

    @Column(length = 500)
    private String notes;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
