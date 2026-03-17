package com.erp.dto.response;

import com.erp.entity.Invoice;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountStatementResponse {
    private String entityName;
    private String entityType; // e.g. "SUPPLIER", "CUSTOMER"
    private Long entityId;

    private BigDecimal openingBalance;
    private BigDecimal closingBalance;
    private String currency;

    // Summary fields for UI
    private BigDecimal totalInvoiced;
    private BigDecimal totalPaid;
    private BigDecimal balance;

    private List<Invoice> invoices;
    private List<StatementLine> lines;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StatementLine {
        private LocalDate date;
        private String referenceType; // "INVOICE", "PAYMENT", "CHECK", "EXPENSE", "DEBT"
        private String referenceNumber;
        private String description;
        private BigDecimal debit;  // مدين (You owe them / They paid you)
        private BigDecimal credit; // دائن (They owe you / You paid them)
        private BigDecimal runningBalance;
    }
}
