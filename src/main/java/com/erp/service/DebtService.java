package com.erp.service;

import com.erp.entity.Debt;
import com.erp.entity.DebtPayment;
import com.erp.repository.DebtRepository;
import com.erp.repository.DebtPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DebtService {

    private final DebtRepository debtRepository;
    private final DebtPaymentRepository debtPaymentRepository;
    private final TreasuryService treasuryService;
    private final ExchangeRateService exchangeRateService;
    private final com.erp.repository.SupplierRepository supplierRepository;
    private final com.erp.repository.CustomerRepository customerRepository;

    public Debt create(String creditorType, Long creditorId,
                        String debtorType, Long debtorId,
                        Long supplierId, BigDecimal amount, String currency,
                        String direction, LocalDate dueDate, Long invoiceId, String notes) {

        BigDecimal exchangeRate = exchangeRateService.getLatestRate(currency, "EGP");

        return debtRepository.save(Debt.builder()
                .creditorType(creditorType).creditorId(creditorId)
                .debtorType(debtorType).debtorId(debtorId)
                .supplierId(supplierId)
                .originalAmount(amount)
                .originalAmountEGP(amount.multiply(exchangeRate))
                .remainingAmount(amount)
                .currency(currency)
                .exchangeRate(exchangeRate)
                .direction(direction)
                .dueDate(dueDate)
                .invoiceId(invoiceId)
                .notes(notes)
                .build());
    }

    private void populateNames(Debt debt) {
        if (debt.getSupplierId() != null) {
            supplierRepository.findById(debt.getSupplierId())
                .ifPresent(s -> debt.setSupplierName(s.getName()));
        }
        if (debt.getCustomerId() != null) {
            customerRepository.findById(debt.getCustomerId())
                .ifPresent(c -> debt.setCustomerName(c.getName()));
        }
    }

    public DebtPayment pay(Long debtId, BigDecimal amount, String currency,
                            String paymentMethod, LocalDate paymentDate, String notes) {

        Debt debt = get(debtId);
        BigDecimal exchangeRate = exchangeRateService.getLatestRate(currency, "EGP");
        BigDecimal amountEGP    = amount.multiply(exchangeRate);

        // Update remaining amount
        BigDecimal newRemaining = debt.getRemainingAmount().subtract(amount);
        if (newRemaining.compareTo(BigDecimal.ZERO) < 0)
            throw new RuntimeException("Payment exceeds remaining debt: " + debt.getRemainingAmount());

        debt.setRemainingAmount(newRemaining);
        debt.setStatus(newRemaining.compareTo(BigDecimal.ZERO) == 0 ? "PAID" : "PARTIAL");
        debtRepository.save(debt);

        DebtPayment payment = debtPaymentRepository.save(DebtPayment.builder()
                .debt(debt)
                .amount(amount).currency(currency)
                .amountEGP(amountEGP).exchangeRate(exchangeRate)
                .paymentMethod(paymentMethod)
                .paymentDate(paymentDate)
                .notes(notes)
                .build());

        // Auto-record treasury: RECEIVABLE collected → CREDIT, PAYABLE paid → DEBIT
        String ownerType = "RECEIVABLE".equals(debt.getDirection()) ? debt.getCreditorType() : debt.getDebtorType();
        Long   ownerId   = "RECEIVABLE".equals(debt.getDirection()) ? debt.getCreditorId()   : debt.getDebtorId();
        String txDirection = "RECEIVABLE".equals(debt.getDirection()) ? "CREDIT" : "DEBIT";

        if (ownerType != null && ownerId != null) {
            treasuryService.record(ownerType, ownerId, currency, txDirection, "DEBT_PAYMENT",
                    amount, amountEGP, exchangeRate,
                    payment.getId(), "DEBT_PAYMENT", paymentDate, "Debt payment: " + notes);
        }

        return payment;
    }

    public List<Debt> getByCreditor(String type, Long id) {
        return debtRepository.findByCreditorTypeAndCreditorId(type, id);
    }

    public List<Debt> getAll() {
        List<Debt> debts = debtRepository.findAll();
        debts.forEach(this::populateNames);
        return debts;
    }

    public List<Debt> getByDebtor(String type, Long id) {
        List<Debt> debts = debtRepository.findByDebtorTypeAndDebtorId(type, id);
        debts.forEach(this::populateNames);
        return debts;
    }

    public List<Debt> getBySupplier(Long supplierId) {
        List<Debt> debts = debtRepository.findBySupplierId(supplierId);
        debts.forEach(this::populateNames);
        return debts;
    }

    public List<Debt> getByStatus(String status) {
        return debtRepository.findByStatus(status);
    }

    public List<DebtPayment> getPayments(Long debtId) {
        return debtPaymentRepository.findByDebtId(debtId);
    }

    public Debt get(Long id) {
        Debt debt = debtRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Debt not found: " + id));
        populateNames(debt);
        return debt;
    }

    public void delete(Long id) {
        debtRepository.deleteById(id);
    }
}
