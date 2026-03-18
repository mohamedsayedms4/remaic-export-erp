package com.erp.repository;

import com.erp.entity.TreasuryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;

public interface TreasuryTransactionRepository extends JpaRepository<TreasuryTransaction, Long> {
    List<TreasuryTransaction> findByTreasuryIdOrderByTransactionDateDesc(Long treasuryId);
    Page<TreasuryTransaction> findByTreasuryIdOrderByTransactionDateDesc(Long treasuryId, Pageable pageable);
    
    List<TreasuryTransaction> findByMasterTreasuryIdOrderByTransactionDateDesc(Long masterTreasuryId);
    Page<TreasuryTransaction> findByMasterTreasuryIdOrderByTransactionDateDesc(Long masterTreasuryId, Pageable pageable);

    @Query("SELECT t FROM TreasuryTransaction t WHERE t.treasury.id = :tid AND t.transactionDate BETWEEN :from AND :to")
    List<TreasuryTransaction> findByTreasuryAndDateRange(
            @Param("tid") Long treasuryId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT t FROM TreasuryTransaction t WHERE t.treasury.id = :tid AND t.transactionDate BETWEEN :from AND :to")
    Page<TreasuryTransaction> findByTreasuryAndDateRange(
            @Param("tid") Long treasuryId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);
}
