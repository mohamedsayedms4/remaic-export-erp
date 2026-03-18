package com.erp.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.Id;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Invoice — covers all transaction types:
 * IMPORT (importer ← supplier), WHOLESALE (warehouse ← importer),
 * RETAIL_PURCHASE (retail ← warehouse), RETAIL_SALE (retail → customer)
 */
@Entity
@Table(name = "invoices")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@RedisHash("Invoice")
@com.fasterxml.jackson.annotation.JsonIdentityInfo(generator = com.fasterxml.jackson.annotation.ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Invoice {

    @Id
    @jakarta.persistence.Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 80)
    private String invoiceNumber;

    @Column(nullable = false)
    @Indexed
    private LocalDate invoiceDate;

    // IMPORT | WHOLESALE | RETAIL_PURCHASE | RETAIL_SALE
    @Column(nullable = false, length = 50)
    private String type;

    // From entity
    @Column(length = 50)
    private String fromType;
    private Long fromId;

    // To entity
    @Column(length = 50)
    @Indexed
    private String toType;
    @Indexed
    private Long toId;

    // Linked supplier (optional)
    private Long supplierId;

    // Linked customer (optional)
    private Long customerId;

    // Currency: EGP | USD | INR
    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "EGP";

    @Column(precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal exchangeRateToEGP = BigDecimal.ONE;

    @Column(precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalDiscount = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal totalAmount;       // in original currency

    @Column(precision = 15, scale = 2)
    private BigDecimal totalAmountEGP;    // converted to EGP

    @Column(precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    // PENDING | PAID | PARTIAL | CANCELLED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private InvoiceStatus status = InvoiceStatus.PENDING;

    // CASH | CREDIT | CHEQUE | TRANSFER
    @Column(length = 30)
    @Builder.Default
    private String paymentMethod = "CASH";

    @Column(length = 1000)
    private String notes;

    // Denormalized names for better printing and history
    private String fromName;
    private String toName;
    private String supplierName;
    private String customerName;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @com.fasterxml.jackson.annotation.JsonManagedReference
    @org.springframework.data.annotation.Transient  // skip during Redis Hash serialization
    private List<InvoiceItem> items = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
