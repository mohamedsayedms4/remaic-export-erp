package com.erp.repository;

import com.erp.entity.Invoice;
import com.erp.entity.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    List<Invoice> findByFromTypeAndFromId(String fromType, Long fromId);
    List<Invoice> findByToTypeAndToId(String toType, Long toId);
    List<Invoice> findByStatus(InvoiceStatus status);
    List<Invoice> findByType(String type);
    List<Invoice> findBySupplierId(Long supplierId);
    List<Invoice> findByCustomerId(Long customerId);

    @Query("SELECT i FROM Invoice i WHERE i.invoiceDate BETWEEN :from AND :to")
    List<Invoice> findByDateRange(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT i FROM Invoice i LEFT JOIN FETCH i.items item LEFT JOIN FETCH item.product WHERE i.id = :id")
    Optional<Invoice> findByIdWithItems(@Param("id") Long id);
}
