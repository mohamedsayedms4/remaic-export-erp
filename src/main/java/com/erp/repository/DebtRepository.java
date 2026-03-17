package com.erp.repository;

import com.erp.entity.Debt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DebtRepository extends JpaRepository<Debt, Long> {
    List<Debt> findByCreditorTypeAndCreditorId(String creditorType, Long creditorId);
    List<Debt> findByDebtorTypeAndDebtorId(String debtorType, Long debtorId);
    List<Debt> findBySupplierId(Long supplierId);
    List<Debt> findByCustomerId(Long customerId);
    List<Debt> findByStatus(String status);
    List<Debt> findByDirection(String direction);
}
