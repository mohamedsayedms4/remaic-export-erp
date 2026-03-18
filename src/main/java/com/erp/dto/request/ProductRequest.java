package com.erp.dto.request;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductRequest {
    // Ownership — "IMPORTER" | "WAREHOUSE" | "RETAIL"
    private String ownerType;
    private Long   ownerId;

    private String name;
    private String sku;
    private String category;
    private String description;

    private BigDecimal importPriceEGP;
    private BigDecimal importPriceUSD;
    private BigDecimal importPriceRMB;

    // "EGP" | "USD" | "RMB"
    private String primaryCurrency;
    private String unit;
    private String notes;

    // New Fields
    private String image;
    private String carton;
    private Integer itemsPerCarton;
    private Integer totalCartons;
}

