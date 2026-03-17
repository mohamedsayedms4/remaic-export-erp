package com.erp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "check_images")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CheckImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String imagePath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "check_record_id")
    @JsonIgnore
    private CheckRecord checkRecord;
}
