package com.erp.repository;

import com.erp.entity.DebtPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DebtPaymentRepository extends JpaRepository<DebtPayment, Long> {
    List<DebtPayment> findByDebtId(Long debtId);
}
