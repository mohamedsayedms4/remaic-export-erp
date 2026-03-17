package com.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Debt record — tracks receivables (لينا) and payables (علينا).
 */
@Entity
@Table(name = "debts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Debt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Who is owed the money
    @Column(length = 50)
    private String creditorType;
    private Long creditorId;

    // Who owes the money
    @Column(length = 50)
    private String debtorType;
    private Long debtorId;

    // Optional supplier link
    private Long supplierId;

    // Optional customer link
    private Long customerId;

    @Transient
    private String supplierName;

    @Transient
    private String customerName;

    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal originalAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal originalAmountEGP;

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal remainingAmount = BigDecimal.ZERO;

    // EGP | USD | INR
    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "EGP";

    @Column(precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal exchangeRate = BigDecimal.ONE;

    // RECEIVABLE (لينا) | PAYABLE (علينا)
    @Column(nullable = false, length = 20)
    private String direction;

    // PENDING | PARTIAL | PAID | OVERDUE
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";

    private LocalDate dueDate;

    // Linked invoice (optional)
    private Long invoiceId;

    @Column(length = 1000)
    private String notes;

    @OneToMany(mappedBy = "debt", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DebtPayment> payments = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
