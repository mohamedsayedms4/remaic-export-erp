package com.erp.dto.request;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateRoleRequest {
    private String name;
    private String description;
    private String scopeType; // "IMPORTER", "WAREHOUSE", "RETAIL", "GLOBAL"
}
