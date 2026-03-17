package com.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


/**
 * Every financial movement (invoice payment, expense, salary, check)
 * auto-creates a TreasuryTransaction in the sub-treasury AND master-treasury.
 */
@Entity
@Table(name = "treasury_transactions")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TreasuryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "treasury_id", nullable = false)
    @JsonIgnoreProperties({"masterTreasury", "hibernateLazyInitializer", "handler"})
    private Treasury treasury;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_treasury_id")
    @JsonIgnore
    private MasterTreasury masterTreasury;

    // CREDIT (in) | DEBIT (out)
    @Column(nullable = false, length = 10)
    private String direction;

    // INVOICE | EXPENSE | SALARY | CHECK | TRANSFER | DEBT_PAYMENT | MANUAL
    @Column(nullable = false, length = 50)
    private String type;

    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    private String currency;

    @Column(precision = 15, scale = 2)
    private BigDecimal amountEGP;

    @Column(precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal exchangeRate = BigDecimal.ONE;

    // Reference to the source record (invoice ID, expense ID, etc.)
    private Long referenceId;

    @Column(length = 50)
    private String referenceType; // "INVOICE", "EXPENSE", "CHECK", etc.

    @Column(nullable = false)
    private LocalDate transactionDate;

    @Column(length = 1000)
    private String notes;

    // Running balance after this transaction
    @Column(precision = 15, scale = 2)
    private BigDecimal balanceAfter;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
