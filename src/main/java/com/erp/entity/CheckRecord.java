package com.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Check/Transfer record — can be incoming (لينا) or outgoing (علينا).
 * Stores transfer images, company info, and multi-currency amounts.
 */
@Entity
@Table(name = "check_records")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CheckRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // "IMPORTER", "WAREHOUSE", "RETAIL"
    @Column(nullable = false, length = 50)
    private String ownerType;

    @Column(nullable = false)
    private Long ownerId;

    // Linked supplier — optional
    private Long supplierId;

    // Linked customer — optional
    private Long customerId;

    @Column(length = 80)
    private String checkNumber;

    // INCOMING (لينا) | OUTGOING (علينا)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String direction = "INCOMING";

    // ─── Amount ─────────────────────────
    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal amount;

    // EGP | USD | INR
    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "EGP";

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amountEGP;

    @Column(precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal exchangeRate = BigDecimal.ONE;

    // ─── Dates ──────────────────────────
    private LocalDate issueDate;
    private LocalDate dueDate;

    // ─── Transfer Info ──────────────────
    @Column(length = 100)
    private String transferNumber;

    @OneToMany(mappedBy = "checkRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private java.util.List<CheckImage> images = new java.util.ArrayList<>();

    // ─── Company Info ───────────────────
    @Column(length = 150)
    private String companyName;

    @Column(length = 50)
    private String companyCode;

    @Column(length = 30)
    private String companyPhone;

    // PENDING | COLLECTED | REJECTED | CANCELLED
    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "PENDING";

    @Column(length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
