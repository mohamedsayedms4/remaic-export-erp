package com.erp.service;

import com.erp.entity.*;
import com.erp.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;
    private final ExpenseRepository expenseRepository;

    /**
     * Smart prediction for autocompletion.
     * Returns a list of maps containing label, value, and type.
     * Uses JPA-based search for consistency and compatibility.
     */
    public List<Map<String, String>> predict(String query, String ownerType, Long ownerId, LocalDate from, LocalDate to) {
        List<Map<String, String>> results = new ArrayList<>();
        if (query == null || query.trim().length() < 2) return results;

        String lowerQuery = query.trim().toLowerCase();
        
        // Products
        productRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId).stream()
            .filter(p -> (p.getName() != null && p.getName().toLowerCase().contains(lowerQuery))
                      || (p.getSku() != null && p.getSku().toLowerCase().contains(lowerQuery)))
            .limit(5)
            .forEach(p -> results.add(Map.of("label", p.getName(), "value", p.getSku() != null ? p.getSku() : "", "type", "PRODUCT", "id", p.getId().toString())));

        // Suppliers
        supplierRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId).stream()
            .filter(s -> (s.getName() != null && s.getName().toLowerCase().contains(lowerQuery))
                      || (s.getCode() != null && s.getCode().toLowerCase().contains(lowerQuery)))
            .limit(5)
            .forEach(s -> results.add(Map.of("label", s.getName(), "value", s.getCode() != null ? s.getCode() : "", "type", "SUPPLIER", "id", s.getId().toString())));

        // Customers
        customerRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId).stream()
            .filter(c -> (c.getName() != null && c.getName().toLowerCase().contains(lowerQuery))
                      || (c.getCode() != null && c.getCode().toLowerCase().contains(lowerQuery)))
            .limit(5)
            .forEach(c -> results.add(Map.of("label", c.getName(), "value", c.getCode() != null ? c.getCode() : "", "type", "CUSTOMER", "id", c.getId().toString())));

        // Invoices
        searchInvoices(lowerQuery, from, to, ownerType, ownerId, org.springframework.data.domain.Pageable.unpaged()).stream()
            .limit(5)
            .forEach(inv -> results.add(Map.of(
                "label", "فاتورة #" + inv.getInvoiceNumber(),
                "value", inv.getTotalAmount() + " " + inv.getCurrency(),
                "type", "INVOICE",
                "id", inv.getId().toString()
            )));

        return results;
    }

    /**
     * Search products with JPA.
     */
    public List<Product> searchProducts(String query, String ownerType, Long ownerId) {
        String lq = query != null ? query.toLowerCase() : "";
        return productRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId).stream()
            .filter(p -> (p.getName() != null && p.getName().toLowerCase().contains(lq))
                      || (p.getSku() != null && p.getSku().toLowerCase().contains(lq)))
            .collect(Collectors.toList());
    }

    /**
     * Search suppliers with JPA.
     */
    public List<Supplier> searchSuppliers(String query, String ownerType, Long ownerId) {
        String lq = query != null ? query.toLowerCase() : "";
        return supplierRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId).stream()
            .filter(s -> (s.getName() != null && s.getName().toLowerCase().contains(lq))
                      || (s.getCode() != null && s.getCode().toLowerCase().contains(lq)))
            .collect(Collectors.toList());
    }

    /**
     * Search invoices with JPA.
     */
    public Page<Invoice> searchInvoices(String query, LocalDate from, LocalDate to, String toType, Long toId, Pageable pageable) {
        String lq = query != null ? query.toLowerCase() : null;
        List<Invoice> list = invoiceRepository.findAll().stream()
            .filter(inv -> lq == null || lq.isEmpty()
                    || (inv.getInvoiceNumber() != null && inv.getInvoiceNumber().toLowerCase().contains(lq))
                    || (inv.getNotes() != null && inv.getNotes().toLowerCase().contains(lq)))
            .filter(inv -> from == null || (inv.getInvoiceDate() != null && !inv.getInvoiceDate().isBefore(from)))
            .filter(inv -> to == null || (inv.getInvoiceDate() != null && !inv.getInvoiceDate().isAfter(to)))
            .filter(inv -> toType == null || toType.equals(inv.getToType()))
            .filter(inv -> toId == null || toId.equals(inv.getToId()))
            .collect(Collectors.toList());
            
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<Invoice> content = (start <= end && start < list.size()) ? list.subList(start, end) : new ArrayList<>();
        return new PageImpl<>(content, pageable, list.size());
    }

    /**
     * Search expenses with JPA.
     */
    public Page<Expense> searchExpenses(String query, LocalDate from, LocalDate to, String ownerType, Long ownerId, Pageable pageable) {
        String lq = query != null ? query.toLowerCase() : null;
        List<Expense> list = expenseRepository.findAll().stream()
            .filter(exp -> lq == null || lq.isEmpty()
                    || (exp.getCategory() != null && exp.getCategory().toLowerCase().contains(lq))
                    || (exp.getDescription() != null && exp.getDescription().toLowerCase().contains(lq)))
            .filter(exp -> from == null || (exp.getExpenseDate() != null && !exp.getExpenseDate().isBefore(from)))
            .filter(exp -> to == null || (exp.getExpenseDate() != null && !exp.getExpenseDate().isAfter(to)))
            .filter(exp -> ownerType == null || ownerType.equals(exp.getOwnerType()))
            .filter(exp -> ownerId == null || ownerId.equals(exp.getOwnerId()))
            .collect(Collectors.toList());
            
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<Expense> content = (start <= end && start < list.size()) ? list.subList(start, end) : new ArrayList<>();
        return new PageImpl<>(content, pageable, list.size());
    }
}
