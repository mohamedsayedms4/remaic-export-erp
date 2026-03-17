package com.erp.dto.request;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployeeRequest {
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private String nationalId;
    private String ownerType;
    private Long ownerId;
    private String position;
    private String department;
    private LocalDate hireDate;
    private BigDecimal baseSalary;
    private String notes;
}
