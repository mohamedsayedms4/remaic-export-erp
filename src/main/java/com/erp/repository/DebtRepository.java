package com.erp.repository;

import com.erp.entity.Debt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface DebtRepository extends JpaRepository<Debt, Long> {
    List<Debt> findByCreditorTypeAndCreditorId(String creditorType, Long creditorId);
    Page<Debt> findByCreditorTypeAndCreditorId(String creditorType, Long creditorId, Pageable pageable);
    
    List<Debt> findByDebtorTypeAndDebtorId(String debtorType, Long debtorId);
    Page<Debt> findByDebtorTypeAndDebtorId(String debtorType, Long debtorId, Pageable pageable);
    
    List<Debt> findBySupplierId(Long supplierId);
    Page<Debt> findBySupplierId(Long supplierId, Pageable pageable);
    
    List<Debt> findByCustomerId(Long customerId);
    Page<Debt> findByCustomerId(Long customerId, Pageable pageable);
    
    List<Debt> findByStatus(String status);
    Page<Debt> findByStatus(String status, Pageable pageable);
    
    List<Debt> findByDirection(String direction);
    Page<Debt> findByDirection(String direction, Pageable pageable);
    Optional<Debt> findByInvoiceId(Long invoiceId);
}
