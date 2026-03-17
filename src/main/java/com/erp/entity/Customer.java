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
 * Customer — people or entities that exchange currencies or buy/sell.
 */
@Entity
@Table(name = "customers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@RedisHash("Customer")
public class Customer {

    @Id
    @jakarta.persistence.Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Which level added this customer: IMPORTER, WAREHOUSE, RETAIL
    @Column(nullable = false, length = 50)
    @Indexed
    private String ownerType;

    @Column(nullable = false)
    @Indexed
    private Long ownerId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 50)
    private String code;

    @Column(length = 30)
    private String phone;
    
    @Column(length = 30)
    private String phone2;

    @Column(length = 100)
    private String email;

    @Column(length = 50)
    private String country;

    @Column(length = 250)
    private String address;

    @Column(length = 500)
    private String bankInfo;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
