package com.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_roles",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "role_id", "entity_id", "entity_type"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    // Which entity this role applies to — null if GLOBAL
    @Column(name = "entity_id")
    private Long entityId;

    // "IMPORTER", "WAREHOUSE", "RETAIL", "GLOBAL"
    @Column(name = "entity_type", length = 50)
    private String entityType;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime assignedAt;
}
