package com.erp.repository;

import com.erp.entity.Invoice;
import com.erp.entity.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    List<Invoice> findByFromTypeAndFromId(String fromType, Long fromId);
    Page<Invoice> findByFromTypeAndFromId(String fromType, Long fromId, Pageable pageable);
    
    List<Invoice> findByToTypeAndToId(String toType, Long toId);
    Page<Invoice> findByToTypeAndToId(String toType, Long toId, Pageable pageable);
    
    List<Invoice> findByStatus(InvoiceStatus status);
    Page<Invoice> findByStatus(InvoiceStatus status, Pageable pageable);
    
    List<Invoice> findByType(String type);
    Page<Invoice> findByType(String type, Pageable pageable);
    
    List<Invoice> findBySupplierId(Long supplierId);
    Page<Invoice> findBySupplierId(Long supplierId, Pageable pageable);
    
    List<Invoice> findByCustomerId(Long customerId);
    Page<Invoice> findByCustomerId(Long customerId, Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.invoiceDate BETWEEN :from AND :to")
    List<Invoice> findByDateRange(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT i FROM Invoice i WHERE i.invoiceDate BETWEEN :from AND :to")
    Page<Invoice> findByDateRange(@Param("from") LocalDate from, @Param("to") LocalDate to, Pageable pageable);

    @Query("SELECT i FROM Invoice i LEFT JOIN FETCH i.items item LEFT JOIN FETCH item.product WHERE i.id = :id")
    Optional<Invoice> findByIdWithItems(@Param("id") Long id);
}
