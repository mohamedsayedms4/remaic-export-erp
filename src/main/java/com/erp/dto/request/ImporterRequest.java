package com.erp.dto.request;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ImporterRequest {
    private String name;
    private String taxNumber;
    private String country;
    private String phone;
    private String email;
    private String address;
    private String notes;
}
