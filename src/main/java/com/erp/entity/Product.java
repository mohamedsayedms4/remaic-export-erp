package com.erp.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.Id;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Product catalog — each entity (Importer / Warehouse / RetailStore) owns its own catalog.
 * Prices stored in 3 currencies: EGP, USD, RMB (Chinese Yuan / Renminbi).
 *
 * ownerType: "IMPORTER" | "WAREHOUSE" | "RETAIL"
 * ownerId  : ID of the corresponding entity record
 */
@Entity
@Table(name = "products",
       indexes = {
           @Index(name = "idx_product_owner", columnList = "owner_type, owner_id")
       })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@RedisHash("Product")
public class Product {

    @Id
    @jakarta.persistence.Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    // SKU is unique PER owner — two different entities may share the same SKU code
    @Column(length = 80)
    private String sku;

    @Column(length = 100)
    @Indexed
    private String category;

    @Column(length = 250)
    private String description;

    // ─── Ownership ───────────────────────────────────────────────
    // "IMPORTER" | "WAREHOUSE" | "RETAIL"
    @Column(name = "owner_type", nullable = false, length = 50)
    @Indexed
    private String ownerType;

    @Column(name = "owner_id", nullable = false)
    @Indexed
    private Long ownerId;

    // ─── Prices (3 currencies) ───────────────────────────────────
    @Column(precision = 15, scale = 2)
    private BigDecimal importPriceEGP;

    @Column(precision = 15, scale = 4)
    private BigDecimal importPriceUSD;

    @Column(precision = 15, scale = 4)
    private BigDecimal importPriceRMB;

    // Which currency is the "primary" for this product
    // Values: "EGP" | "USD" | "RMB"
    @Column(length = 10)
    @Builder.Default
    private String primaryCurrency = "EGP";

    // Unit of measure (e.g. kg, piece, box)
    @Column(length = 50)
    private String unit;

    // ─── Image & Packaging ──────────────────────────────────────
    @Column(length = 500)
    private String image;

    @Column(length = 150)
    private String carton; // Carton description/type

    @Column
    private Integer itemsPerCarton; // Number of pieces in one carton

    @Column
    private Integer totalCartons; // Total number of cartons in stock

    // ─── Total Inventory Value (Calculated) ─────────────────────
    @Column(precision = 15, scale = 2)
    private BigDecimal totalPriceEGP;

    @Column(precision = 15, scale = 4)
    private BigDecimal totalPriceUSD;

    @Column(precision = 15, scale = 4)
    private BigDecimal totalPriceRMB;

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

