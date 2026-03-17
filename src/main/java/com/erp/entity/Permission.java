package com.erp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "permissions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. "invoices", "products", "treasury"
    @Column(nullable = false, length = 100)
    private String resource;

    // e.g. "read", "write", "delete", "approve"
    @Column(nullable = false, length = 50)
    private String action;

    @Column(length = 250)
    private String description;
}
