package com.erp.dto.request;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RetailStoreRequest {
    private String name;
    private String address;
    private String phone;
    private String email;
    private String notes;
}
