package com.erp.service;

import com.erp.entity.*;
import com.erp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TreasuryService {

    private final TreasuryRepository treasuryRepository;
    private final MasterTreasuryRepository masterTreasuryRepository;
    private final TreasuryTransactionRepository transactionRepository;

    // ─── Get or create sub-treasury ────────────────────────────────
    public Treasury getOrCreate(String ownerType, Long ownerId, String currency) {
        return treasuryRepository
                .findByOwnerTypeAndOwnerIdAndCurrency(ownerType, ownerId, currency)
                .orElseGet(() -> {
                    MasterTreasury master = getOrCreateMaster(currency);
                    return treasuryRepository.save(Treasury.builder()
                            .ownerType(ownerType)
                            .ownerId(ownerId)
                            .currency(currency)
                            .masterTreasury(master)
                            .balance(BigDecimal.ZERO)
                            .build());
                });
    }

    // ─── Get or create master treasury ─────────────────────────────
    public MasterTreasury getOrCreateMaster(String currency) {
        return masterTreasuryRepository.findByCurrency(currency)
                .orElseGet(() -> masterTreasuryRepository.save(MasterTreasury.builder()
                        .name("Master Treasury - " + currency)
                        .currency(currency)
                        .balance(BigDecimal.ZERO)
                        .build()));
    }

    /**
     * Record a transaction — auto updates sub-treasury AND master treasury balances.
     * direction: "CREDIT" (money in) or "DEBIT" (money out)
     */
    @Caching(evict = {
        @CacheEvict(value = "treasurySummary", allEntries = true),
        @CacheEvict(value = "quickBalances", allEntries = true),
        @CacheEvict(value = "supplierStatements", allEntries = true),
        @CacheEvict(value = "customerStatements", allEntries = true),
        @CacheEvict(value = "treasuryStatements", key = "#referenceId", condition = "#referenceId != null")
    })
    public TreasuryTransaction record(
            String ownerType, Long ownerId, String currency,
            String direction, String type,
            BigDecimal amount, BigDecimal amountEGP, BigDecimal exchangeRate,
            Long referenceId, String referenceType, LocalDate date, String notes) {

        Treasury treasury = getOrCreate(ownerType, ownerId, currency);
        MasterTreasury master = treasury.getMasterTreasury();

        // Update sub-treasury balance
        BigDecimal newSubBalance;
        if ("CREDIT".equals(direction)) {
            newSubBalance = treasury.getBalance().add(amount);
        } else {
            newSubBalance = treasury.getBalance().subtract(amount);
            if (newSubBalance.compareTo(BigDecimal.ZERO) < 0)
                throw new RuntimeException("Insufficient treasury balance");
        }
        treasury.setBalance(newSubBalance);
        treasuryRepository.save(treasury);

        // Update master treasury balance (using the transaction's original currency amount)
        if (master != null) {
            BigDecimal masterDelta = amount;
            BigDecimal newMasterBalance = "CREDIT".equals(direction)
                    ? master.getBalance().add(masterDelta)
                    : master.getBalance().subtract(masterDelta);
            master.setBalance(newMasterBalance);
            masterTreasuryRepository.save(master);
        }

        // Save transaction record
        TreasuryTransaction tx = TreasuryTransaction.builder()
                .treasury(treasury)
                .masterTreasury(master)
                .direction(direction)
                .type(type)
                .amount(amount)
                .currency(currency)
                .amountEGP(amountEGP != null ? amountEGP : amount)
                .exchangeRate(exchangeRate != null ? exchangeRate : BigDecimal.ONE)
                .referenceId(referenceId)
                .referenceType(referenceType)
                .transactionDate(date)
                .notes(notes)
                .balanceAfter(newSubBalance)
                .build();

        return transactionRepository.save(tx);
    }

    // ─── Treasury transfer between entities ────────────────────────
    public void transfer(String fromType, Long fromId, String toType, Long toId,
                         String currency, BigDecimal amount, BigDecimal amountEGP,
                         BigDecimal exchangeRate, String notes) {
        record(fromType, fromId, currency, "DEBIT",  "TRANSFER", amount, amountEGP, exchangeRate, null, "TRANSFER", LocalDate.now(), "Transfer out: " + notes);
        record(toType,   toId,   currency, "CREDIT", "TRANSFER", amount, amountEGP, exchangeRate, null, "TRANSFER", LocalDate.now(), "Transfer in: "  + notes);
    }

    // ─── Currency Exchange ─────────────────────────────────────────
    public void currencyExchange(String ownerType, Long ownerId,
                                 String fromCurrency, String toCurrency,
                                 BigDecimal amountFrom, BigDecimal amountTo,
                                 BigDecimal exchangeRate, String notes) {
        // Debit the 'from' currency (selling)
        record(ownerType, ownerId, fromCurrency, "DEBIT", "EXCHANGE",
               amountFrom, amountFrom.multiply(exchangeRate), exchangeRate,
               null, "EXCHANGE", LocalDate.now(), "Currency exchange sold: " + notes);
        
        // Credit the 'to' currency (buying)
        record(ownerType, ownerId, toCurrency, "CREDIT", "EXCHANGE",
               amountTo, amountTo.multiply(exchangeRate), exchangeRate,
               null, "EXCHANGE", LocalDate.now(), "Currency exchange bought: " + notes);
    }

    public void currencyExchangeByTreasuryIds(Long fromTreasuryId, Long toTreasuryId,
                                              BigDecimal amount, BigDecimal exchangeRate, String notes) {
        Treasury fromTreasury = treasuryRepository.findById(fromTreasuryId)
                .orElseThrow(() -> new RuntimeException("Source Treasury not found"));
        Treasury toTreasury = treasuryRepository.findById(toTreasuryId)
                .orElseThrow(() -> new RuntimeException("Target Treasury not found"));

        // Debit the 'from' currency (selling)
        record(fromTreasury.getOwnerType(), fromTreasury.getOwnerId(), fromTreasury.getCurrency(),
               "DEBIT", "EXCHANGE",
               amount, amount.multiply(exchangeRate), exchangeRate,
               null, "EXCHANGE", LocalDate.now(), "Currency exchange sold: " + notes);

        // Credit the 'to' currency (buying)
        BigDecimal amountTo = amount.multiply(exchangeRate);
        record(toTreasury.getOwnerType(), toTreasury.getOwnerId(), toTreasury.getCurrency(),
               "CREDIT", "EXCHANGE",
               amountTo, amountTo, exchangeRate,
               null, "EXCHANGE", LocalDate.now(), "Currency exchange bought: " + notes);
    }

    // ─── Queries ────────────────────────────────────────────────────
    @Cacheable(value = "treasuries", key = "#ownerType + '-' + #ownerId")
    public List<Treasury> getByOwner(String ownerType, Long ownerId) {
        return treasuryRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }

    @Cacheable(value = "treasuryStatements", key = "#treasuryId + '-' + #from + '-' + #to")
    public List<TreasuryTransaction> getStatement(Long treasuryId, LocalDate from, LocalDate to) {
        if (from != null && to != null)
            return transactionRepository.findByTreasuryAndDateRange(treasuryId, from, to);
        return transactionRepository.findByTreasuryIdOrderByTransactionDateDesc(treasuryId);
    }
    public Page<TreasuryTransaction> getStatement(Long treasuryId, LocalDate from, LocalDate to, Pageable pageable) {
        if (from != null && to != null)
            return transactionRepository.findByTreasuryAndDateRange(treasuryId, from, to, pageable);
        return transactionRepository.findByTreasuryIdOrderByTransactionDateDesc(treasuryId, pageable);
    }

    @Cacheable(value = "treasuryStatements", key = "'master-' + #masterTreasuryId")
    public List<TreasuryTransaction> getMasterStatement(Long masterTreasuryId) {
        return transactionRepository.findByMasterTreasuryIdOrderByTransactionDateDesc(masterTreasuryId);
    }
    public Page<TreasuryTransaction> getMasterStatement(Long masterTreasuryId, Pageable pageable) {
        return transactionRepository.findByMasterTreasuryIdOrderByTransactionDateDesc(masterTreasuryId, pageable);
    }

    @Cacheable(value = "treasurySummary")
    public List<MasterTreasury> getAllMasterTreasuries() {
        // Auto-fix any sub-treasuries missing master link
        List<Treasury> allTreasuries = treasuryRepository.findAll();
        for (Treasury t : allTreasuries) {
            if (t.getMasterTreasury() == null) {
                t.setMasterTreasury(getOrCreateMaster(t.getCurrency()));
                treasuryRepository.save(t);
            }
        }

        List<MasterTreasury> masters = masterTreasuryRepository.findAll();
        // Recalculate Master Treasury balances based on Sub-Treasuries
        for (MasterTreasury m : masters) {
            BigDecimal sum = allTreasuries.stream()
                    .filter(t -> t.getCurrency().equals(m.getCurrency()))
                    .map(Treasury::getBalance)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                    
            if (m.getBalance().compareTo(sum) != 0) {
                m.setBalance(sum);
                masterTreasuryRepository.save(m);
            }
        }
        return masters;
    }
}
