package com.erp.dto.request;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalaryRequest {
    private Long employeeId;
    private Integer salaryMonth;
    private Integer salaryYear;
    private BigDecimal bonuses;
    private BigDecimal deductions;
    private String notes;
}
