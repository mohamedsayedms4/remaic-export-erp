package com.erp.dto.request;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AssignRoleRequest {
    private Long roleId;
    private String entityType;  // "IMPORTER", "WAREHOUSE", "RETAIL", "GLOBAL"
    private Long entityId;      // null for GLOBAL
}
