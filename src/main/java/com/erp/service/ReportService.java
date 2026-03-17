package com.erp.service;

import com.erp.dto.response.AccountStatementResponse;
import com.erp.dto.response.AccountStatementResponse.StatementLine;
import com.erp.entity.*;
import com.erp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final InvoiceRepository invoiceRepository;
    private final CheckRecordRepository checkRepository;
    private final ExpenseRepository expenseRepository;
    private final DebtRepository debtRepository;
    private final SupplierService supplierService;
    private final CustomerService customerService;
    private final TreasuryService treasuryService;

    @Cacheable(value = "supplierStatements", key = "#supplierId + '-' + #currency + '-' + #from + '-' + #to")
    public AccountStatementResponse getSupplierStatement(Long supplierId, String currency, LocalDate from, LocalDate to) {
        Supplier supplier = supplierService.get(supplierId);

        List<StatementLine> allLines = new ArrayList<>();

        // 1. Invoices
        List<Invoice> invoices = invoiceRepository.findBySupplierId(supplierId);
        for (Invoice inv : invoices) {
            if (!inv.getCurrency().equals(currency)) continue;
            // If IMPORT invoice (we buy from supplier) -> increases our debt to them (Credit)
            boolean weBuy = "IMPORT".equals(inv.getType()) || "WHOLESALE".equals(inv.getType());
            allLines.add(StatementLine.builder()
                    .date(inv.getInvoiceDate())
                    .referenceType("INVOICE")
                    .referenceNumber(inv.getInvoiceNumber())
                    .description("Invoice " + inv.getType())
                    .debit(weBuy ? BigDecimal.ZERO : inv.getTotalAmount())
                    .credit(weBuy ? inv.getTotalAmount() : BigDecimal.ZERO)
                    .build());
        }

        // 2. Checks
        List<CheckRecord> checks = checkRepository.findBySupplierId(supplierId);
        for (CheckRecord check : checks) {
            if (!check.getCurrency().equals(currency)) continue;
            // OUTGOING check (we pay supplier) -> reduces our debt (Debit)
            boolean wePay = "OUTGOING".equals(check.getDirection());
            allLines.add(StatementLine.builder()
                    .date(check.getIssueDate())
                    .referenceType("CHECK")
                    .referenceNumber(check.getCheckNumber())
                    .description("Check " + check.getStatus())
                    .debit(wePay ? check.getAmount() : BigDecimal.ZERO)
                    .credit(wePay ? BigDecimal.ZERO : check.getAmount())
                    .build());
        }

        // 3. Debts (Opening balances or manual debts)
        List<Debt> debts = debtRepository.findBySupplierId(supplierId);
        for (Debt debt : debts) {
            if (!debt.getCurrency().equals(currency)) continue;
            boolean theyOweUs = "RECEIVABLE".equals(debt.getDirection());
            allLines.add(StatementLine.builder()
                    .date(debt.getCreatedAt().toLocalDate())
                    .referenceType("DEBT")
                    .referenceNumber("DEBT-" + debt.getId())
                    .description(debt.getNotes())
                    .debit(theyOweUs ? debt.getOriginalAmount() : BigDecimal.ZERO)
                    .credit(theyOweUs ? BigDecimal.ZERO : debt.getOriginalAmount())
                    .build());

            // Include Debt Payments
            for (DebtPayment payment : debt.getPayments()) {
                // We pay them (Debit) or they pay us (Credit)
                boolean wePay = "PAYABLE".equals(debt.getDirection());
                allLines.add(StatementLine.builder()
                        .date(payment.getPaymentDate())
                        .referenceType("DEBT_PAYMENT")
                        .referenceNumber("PAY-" + payment.getId())
                        .description(payment.getNotes())
                        .debit(wePay ? payment.getAmount() : BigDecimal.ZERO)
                        .credit(wePay ? BigDecimal.ZERO : payment.getAmount())
                        .build());
            }
        }

        // 4. Expenses linked to supplier
        List<Expense> expenses = expenseRepository.findBySupplierId(supplierId);
        for (Expense exp : expenses) {
            if (!exp.getCurrency().equals(currency)) continue;
            // Expense recorded against supplier -> We paid them (Debit)
            allLines.add(StatementLine.builder()
                    .date(exp.getExpenseDate())
                    .referenceType("EXPENSE")
                    .referenceNumber("EXP-" + exp.getId())
                    .description(exp.getCategory() + ": " + exp.getDescription())
                    .debit(exp.getAmount())
                    .credit(BigDecimal.ZERO)
                    .build());
        }

        // Sort all by date
        allLines.sort(Comparator.comparing(StatementLine::getDate));

        BigDecimal openingBalance = BigDecimal.ZERO;
        List<StatementLine> linesInRange = new ArrayList<>();
        BigDecimal runningBalance = BigDecimal.ZERO;
        BigDecimal totalInvoiced = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;

        for (StatementLine line : allLines) {
            BigDecimal debit = line.getDebit() != null ? line.getDebit() : BigDecimal.ZERO;
            BigDecimal credit = line.getCredit() != null ? line.getCredit() : BigDecimal.ZERO;
            runningBalance = runningBalance.add(credit).subtract(debit);
            line.setRunningBalance(runningBalance);

            if (from != null && line.getDate().isBefore(from)) {
                openingBalance = runningBalance;
            } else if (isWithinDate(line.getDate(), from, to)) {
                linesInRange.add(line);
                if ("INVOICE".equals(line.getReferenceType())) {
                    totalInvoiced = totalInvoiced.add(credit);
                } else {
                    totalPaid = totalPaid.add(debit);
                }
            }
        }

        return AccountStatementResponse.builder()
                .entityName(supplier.getName())
                .entityType("SUPPLIER")
                .entityId(supplier.getId())
                .currency(currency)
                .openingBalance(openingBalance)
                .closingBalance(runningBalance)
                .totalInvoiced(totalInvoiced)
                .totalPaid(totalPaid)
                .balance(runningBalance)
                .invoices(invoices)
                .lines(linesInRange)
                .build();
    }

    @Cacheable(value = "customerStatements", key = "#customerId + '-' + #currency + '-' + #from + '-' + #to")
    public AccountStatementResponse getCustomerStatement(Long customerId, String currency, LocalDate from, LocalDate to) {
        Customer customer = customerService.get(customerId);

        List<StatementLine> allLines = new ArrayList<>();

        // 1. Invoices
        List<Invoice> invoices = invoiceRepository.findByCustomerId(customerId);
        for (Invoice inv : invoices) {
            if (!inv.getCurrency().equals(currency)) continue;
            // If RETAIL_SALE (we sell to customer) -> increases their debt to us (Debit)
            boolean weSell = "RETAIL_SALE".equals(inv.getType()) || "WHOLESALE".equals(inv.getType());
            allLines.add(StatementLine.builder()
                    .date(inv.getInvoiceDate())
                    .referenceType("INVOICE")
                    .referenceNumber(inv.getInvoiceNumber())
                    .description("Invoice " + inv.getType())
                    .debit(weSell ? inv.getTotalAmount() : BigDecimal.ZERO)
                    .credit(weSell ? BigDecimal.ZERO : inv.getTotalAmount())
                    .build());
        }

        // 2. Checks
        List<CheckRecord> checks = checkRepository.findByCustomerId(customerId);
        for (CheckRecord check : checks) {
            if (!check.getCurrency().equals(currency)) continue;
            // INCOMING check (they pay us) -> reduces their debt (Credit)
            boolean theyPay = "INCOMING".equals(check.getDirection());
            allLines.add(StatementLine.builder()
                    .date(check.getIssueDate())
                    .referenceType("CHECK")
                    .referenceNumber(check.getCheckNumber())
                    .description("Check " + check.getStatus())
                    .debit(theyPay ? BigDecimal.ZERO : check.getAmount())
                    .credit(theyPay ? check.getAmount() : BigDecimal.ZERO)
                    .build());
        }

        // 3. Debts
        List<Debt> debts = debtRepository.findByCustomerId(customerId);
        for (Debt debt : debts) {
            if (!debt.getCurrency().equals(currency)) continue;
            boolean theyOweUs = "RECEIVABLE".equals(debt.getDirection());
            allLines.add(StatementLine.builder()
                    .date(debt.getCreatedAt().toLocalDate())
                    .referenceType("DEBT")
                    .referenceNumber("DEBT-" + debt.getId())
                    .description(debt.getNotes())
                    .debit(theyOweUs ? debt.getOriginalAmount() : BigDecimal.ZERO)
                    .credit(theyOweUs ? BigDecimal.ZERO : debt.getOriginalAmount())
                    .build());

            // Include Debt Payments
            for (DebtPayment payment : debt.getPayments()) {
                // They pay us (Credit) or we pay them (Debit)
                boolean theyPay = "RECEIVABLE".equals(debt.getDirection());
                allLines.add(StatementLine.builder()
                        .date(payment.getPaymentDate())
                        .referenceType("DEBT_PAYMENT")
                        .referenceNumber("PAY-" + payment.getId())
                        .description(payment.getNotes())
                        .debit(theyPay ? BigDecimal.ZERO : payment.getAmount())
                        .credit(theyPay ? payment.getAmount() : BigDecimal.ZERO)
                        .build());
            }
        }

        // Sort all by date
        allLines.sort(Comparator.comparing(StatementLine::getDate));

        BigDecimal openingBalance = BigDecimal.ZERO;
        List<StatementLine> linesInRange = new ArrayList<>();
        BigDecimal runningBalance = BigDecimal.ZERO;
        BigDecimal totalInvoiced = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;

        for (StatementLine line : allLines) {
            BigDecimal debit = line.getDebit() != null ? line.getDebit() : BigDecimal.ZERO;
            BigDecimal credit = line.getCredit() != null ? line.getCredit() : BigDecimal.ZERO;
            runningBalance = runningBalance.add(debit).subtract(credit);
            line.setRunningBalance(runningBalance);

            if (from != null && line.getDate().isBefore(from)) {
                openingBalance = runningBalance;
            } else if (isWithinDate(line.getDate(), from, to)) {
                linesInRange.add(line);
                if ("INVOICE".equals(line.getReferenceType())) {
                    totalInvoiced = totalInvoiced.add(debit);
                } else {
                    totalPaid = totalPaid.add(credit);
                }
            }
        }

        return AccountStatementResponse.builder()
                .entityName(customer.getName())
                .entityType("CUSTOMER")
                .entityId(customer.getId())
                .currency(currency)
                .openingBalance(openingBalance)
                .closingBalance(runningBalance)
                .totalInvoiced(totalInvoiced)
                .totalPaid(totalPaid)
                .balance(runningBalance)
                .invoices(invoices)
                .lines(linesInRange)
                .build();
    }

    @Cacheable(value = "treasurySummary")
    public java.util.List<MasterTreasury> getTreasuryBalancesSummary() {
        return treasuryService.getAllMasterTreasuries();
    }

    @Cacheable(value = "quickBalances", key = "'supplier-' + #supplierId + '-' + #currency")
    public BigDecimal getQuickSupplierBalance(Long supplierId, String currency) {
        // We can reuse the logic but skip line generation for speed
        // Actually, for a truly "quick" balance, we should use repository sums.
        // But to keep consistency with the statement logic:
        Supplier supplier = supplierService.get(supplierId);
        BigDecimal balance = BigDecimal.ZERO;

        // 1. Invoices
        List<Invoice> invoices = invoiceRepository.findBySupplierId(supplierId);
        for (Invoice inv : invoices) {
            if (!inv.getCurrency().equals(currency)) continue;
            boolean weBuy = "IMPORT".equals(inv.getType()) || "WHOLESALE".equals(inv.getType());
            if (weBuy) balance = balance.add(inv.getTotalAmount());
            else balance = balance.subtract(inv.getTotalAmount());
        }

        // 2. Checks
        List<CheckRecord> checks = checkRepository.findBySupplierId(supplierId);
        for (CheckRecord check : checks) {
            if (!check.getCurrency().equals(currency)) continue;
            boolean wePay = "OUTGOING".equals(check.getDirection());
            if (wePay) balance = balance.subtract(check.getAmount());
            else balance = balance.add(check.getAmount());
        }

        // 3. Debts
        List<Debt> debts = debtRepository.findBySupplierId(supplierId);
        for (Debt debt : debts) {
            if (!debt.getCurrency().equals(currency)) continue;
            boolean theyOweUs = "RECEIVABLE".equals(debt.getDirection());
            if (theyOweUs) balance = balance.subtract(debt.getOriginalAmount());
            else balance = balance.add(debt.getOriginalAmount());

            for (DebtPayment payment : debt.getPayments()) {
                boolean wePay = "PAYABLE".equals(debt.getDirection());
                if (wePay) balance = balance.subtract(payment.getAmount());
                else balance = balance.add(payment.getAmount());
            }
        }

        // 4. Expenses
        List<Expense> expenses = expenseRepository.findBySupplierId(supplierId);
        for (Expense exp : expenses) {
            if (!exp.getCurrency().equals(currency)) continue;
            balance = balance.subtract(exp.getAmount());
        }

        return balance;
    }

    @Cacheable(value = "quickBalances", key = "'customer-' + #customerId + '-' + #currency")
    public BigDecimal getQuickCustomerBalance(Long customerId, String currency) {
        Customer customer = customerService.get(customerId);
        BigDecimal balance = BigDecimal.ZERO;

        // 1. Invoices
        List<Invoice> invoices = invoiceRepository.findByCustomerId(customerId);
        for (Invoice inv : invoices) {
            if (!inv.getCurrency().equals(currency)) continue;
            boolean weSell = "RETAIL_SALE".equals(inv.getType()) || "WHOLESALE".equals(inv.getType());
            if (weSell) balance = balance.add(inv.getTotalAmount());
            else balance = balance.subtract(inv.getTotalAmount());
        }

        // 2. Checks
        List<CheckRecord> checks = checkRepository.findByCustomerId(customerId);
        for (CheckRecord check : checks) {
            if (!check.getCurrency().equals(currency)) continue;
            boolean theyPay = "INCOMING".equals(check.getDirection());
            if (theyPay) balance = balance.subtract(check.getAmount());
            else balance = balance.add(check.getAmount());
        }

        // 3. Debts
        List<Debt> debts = debtRepository.findByCustomerId(customerId);
        for (Debt debt : debts) {
            if (!debt.getCurrency().equals(currency)) continue;
            boolean theyOweUs = "RECEIVABLE".equals(debt.getDirection());
            if (theyOweUs) balance = balance.add(debt.getOriginalAmount());
            else balance = balance.subtract(debt.getOriginalAmount());

            for (DebtPayment payment : debt.getPayments()) {
                boolean theyPay = "RECEIVABLE".equals(debt.getDirection());
                if (theyPay) balance = balance.subtract(payment.getAmount());
                else balance = balance.add(payment.getAmount());
            }
        }

        return balance;
    }

    private boolean isWithinDate(LocalDate date, LocalDate from, LocalDate to) {
        if (date == null) return false;
        if (from != null && date.isBefore(from)) return false;
        if (to != null && date.isAfter(to)) return false;
        return true;
    }
}
