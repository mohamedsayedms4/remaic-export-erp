package com.erp.dto.request;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SupplierRequest {
    private String name;
    private String code;
    private String phone;
    private String phone2;
    private String email;
    private String country;
    private String address;
    private String bankInfo;
    private String ownerType; // "IMPORTER", "WAREHOUSE", "RETAIL"
    private Long ownerId;
    private String notes;
}
