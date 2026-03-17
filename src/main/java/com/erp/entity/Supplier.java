package com.erp.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.Id;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.time.LocalDateTime;

/**
 * A supplier/company that any entity (Importer/Warehouse/Retail) deals with.
 * Each entity has its own set of suppliers.
 * Has a full account statement (invoices + checks + debts + payments).
 */
@Entity
@Table(name = "suppliers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@RedisHash("Supplier")
public class Supplier {

    @Id
    @jakarta.persistence.Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    // Unique code for quick lookup
    @Column(unique = true, length = 50)
    private String code;

    @Column(length = 30)
    private String phone;

    @Column(length = 30)
    private String phone2;

    @Column(length = 150)
    private String email;

    @Column(length = 100)
    private String country;

    @Column(length = 250)
    private String address;

    @Column(length = 250)
    private String bankInfo;

    // Which entity owns this supplier — "IMPORTER", "WAREHOUSE", "RETAIL"
    @Column(nullable = false, length = 50)
    @Indexed
    private String ownerType;

    // ID of the owning entity
    @Column(nullable = false)
    @Indexed
    private Long ownerId;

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
