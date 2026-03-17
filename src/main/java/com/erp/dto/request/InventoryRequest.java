package com.erp.dto.request;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryRequest {
    private Long productId;
    private String ownerType; // "IMPORTER", "WAREHOUSE", "RETAIL"
    private Long ownerId;
    private Integer quantity;
    private Integer minQuantity;
    private BigDecimal sellingPrice;
    private String notes;
}
