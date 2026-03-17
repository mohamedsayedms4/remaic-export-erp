package com.erp.service;

import com.erp.entity.*;
import com.erp.repository.*;
import com.erp.repository.redis.InvoiceRedisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;
    private final InvoiceRedisRepository invoiceRedisRepository;
    private final InventoryService inventoryService;
    private final TreasuryService treasuryService;
    private final ExchangeRateService exchangeRateService;

    @Caching(evict = {
        @CacheEvict(value = "invoices", allEntries = true),
        @CacheEvict(value = "quickBalances", allEntries = true),
        @CacheEvict(value = "supplierStatements", allEntries = true),
        @CacheEvict(value = "customerStatements", allEntries = true)
    })
    public Invoice create(String invoiceNumber, LocalDate date, String type,
                          String fromType, Long fromId,
                          String toType, Long toId, Long supplierId, Long customerId,
                          String currency, String paymentMethod, String notes,
                          List<Map<String, Object>> items) {

        BigDecimal exchangeRate = exchangeRateService.getLatestRate(currency, "EGP");

        Invoice invoice = Invoice.builder()
                .invoiceNumber(invoiceNumber)
                .invoiceDate(date)
                .type(type)
                .fromType(fromType).fromId(fromId)
                .toType(toType).toId(toId)
                .supplierId(supplierId)
                .customerId(customerId)
                .currency(currency)
                .exchangeRateToEGP(exchangeRate)
                .paymentMethod(paymentMethod)
                .notes(notes)
                .build();

        BigDecimal totalAmount  = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;

        for (Map<String, Object> item : items) {
            Object productIdObj = item.get("productId");
            Object quantityObj = item.get("quantity");
            Object unitPriceObj = item.get("unitPrice");

            if (productIdObj == null || quantityObj == null || unitPriceObj == null) {
                throw new IllegalArgumentException("Missing required item fields (productId, quantity, unitPrice). Item: " + item);
            }

            Long productId  = Long.valueOf(productIdObj.toString());
            int  quantity   = Integer.parseInt(quantityObj.toString());
            BigDecimal unitPrice = new BigDecimal(unitPriceObj.toString());
            
            BigDecimal discount = (item.containsKey("discount") && item.get("discount") != null)
                    ? new BigDecimal(item.get("discount").toString()) : BigDecimal.ZERO;
            String itemNotes = (item.containsKey("notes") && item.get("notes") != null) 
                    ? item.get("notes").toString() : null;

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

            BigDecimal subtotal    = unitPrice.multiply(BigDecimal.valueOf(quantity)).subtract(discount);
            BigDecimal subtotalEGP = subtotal.multiply(exchangeRate);

            InvoiceItem invItem = InvoiceItem.builder()
                    .invoice(invoice)
                    .product(product)
                    .quantity(quantity)
                    .unitPrice(unitPrice)
                    .discount(discount)
                    .subtotal(subtotal)
                    .subtotalEGP(subtotalEGP)
                    .notes(itemNotes)
                    .build();
            invoice.getItems().add(invItem);

            totalAmount  = totalAmount.add(subtotal);
            totalDiscount = totalDiscount.add(discount);

            // ── Update inventory (deduct from source, add to destination)
            try {
                if (fromType != null && fromId != null)
                    inventoryService.getByOwner(fromType, fromId).stream()
                            .filter(inv -> inv.getProduct().getId().equals(productId))
                            .findFirst()
                            .ifPresent(inv -> inventoryService.adjustQuantity(inv.getId(), -quantity));

                if (toType != null && toId != null)
                    inventoryService.getByOwner(toType, toId).stream()
                            .filter(inv -> inv.getProduct().getId().equals(productId))
                            .findFirst()
                            .ifPresent(inv -> inventoryService.adjustQuantity(inv.getId(), +quantity));
            } catch (RuntimeException e) {
                // Log insufficient stock but don't block invoice creation
            }
        }

        invoice.setTotalDiscount(totalDiscount);
        invoice.setTotalAmount(totalAmount);
        invoice.setTotalAmountEGP(totalAmount.multiply(exchangeRate));

        log.debug("💾 Starting invoice creation: {}", invoiceNumber);
        Invoice saved = invoiceRepository.save(invoice);
        log.debug("✅ JPA Save completed for: {}", saved.getId());
        
        log.debug("🚀 Attempting Redis OM save for: {}...", saved.getId());
        invoiceRedisRepository.save(saved);
        log.debug("✨ Redis OM Save completed.");
        
        // ── Auto-record treasury transaction if CASH payment ──────────
        if ("CASH".equals(paymentMethod) && InvoiceStatus.PAID.equals(invoice.getStatus())) {
            String ownerType = fromType != null ? fromType : toType;
            Long   ownerId   = fromType != null ? fromId   : toId;
            if (ownerType != null && ownerId != null) {
                treasuryService.record(ownerType, ownerId, currency,
                        "DEBIT", "INVOICE",
                        totalAmount, totalAmount.multiply(exchangeRate), exchangeRate,
                        saved.getId(), "INVOICE", date, "Invoice: " + invoiceNumber);
            }
        }

        return saved;
    }

    private final DebtService debtService;

    @Caching(evict = {
        @CacheEvict(value = "invoices", allEntries = true),
        @CacheEvict(value = "quickBalances", allEntries = true),
        @CacheEvict(value = "supplierStatements", allEntries = true),
        @CacheEvict(value = "customerStatements", allEntries = true)
    })
    public Invoice updateStatus(Long id, String status, BigDecimal paidAmount) {
        Invoice inv = get(id);
        InvoiceStatus newStatus = InvoiceStatus.valueOf(status.toUpperCase());
        inv.setStatus(newStatus);
        
        if (newStatus == InvoiceStatus.PARTIAL && paidAmount != null) {
            BigDecimal debtAmount = inv.getTotalAmount().subtract(paidAmount);
            if (debtAmount.compareTo(BigDecimal.ZERO) > 0) {
                // Determine Debt direction and participants
                String direction = "RECEIVABLE";
                String creditorType = inv.getFromType();
                Long creditorId = inv.getFromId();
                String debtorType = inv.getToType();
                Long debtorId = inv.getToId();

                if ("IMPORT".equals(inv.getType())) {
                    direction = "PAYABLE";
                }

                debtService.create(
                    creditorType, creditorId,
                    debtorType, debtorId,
                    inv.getSupplierId(), debtAmount, inv.getCurrency(),
                    direction, LocalDate.now().plusMonths(1), inv.getId(), 
                    "Remaining from partial invoice: " + inv.getInvoiceNumber()
                );

                // Record the paid portion in treasury
                String treasuryOwnerType = ("IMPORT".equals(inv.getType()) || "RETAIL_PURCHASE".equals(inv.getType())) ? inv.getToType() : inv.getFromType();
                Long treasuryOwnerId = ("IMPORT".equals(inv.getType()) || "RETAIL_PURCHASE".equals(inv.getType())) ? inv.getToId() : inv.getFromId();
                String txDir = ("IMPORT".equals(inv.getType()) || "RETAIL_PURCHASE".equals(inv.getType())) ? "DEBIT" : "CREDIT";

                if (treasuryOwnerType != null && treasuryOwnerId != null) {
                    treasuryService.record(treasuryOwnerType, treasuryOwnerId, inv.getCurrency(),
                        txDir, "INVOICE", paidAmount, paidAmount.multiply(inv.getExchangeRateToEGP()), 
                        inv.getExchangeRateToEGP(), inv.getId(), "INVOICE", LocalDate.now(), 
                        "Partial payment for " + inv.getInvoiceNumber());
                }
            }
        }
        
        Invoice saved = invoiceRepository.save(inv);
        invoiceRedisRepository.save(saved);
        return saved;
    }

    public List<Invoice> getByFromEntity(String fromType, Long fromId) {
        return invoiceRepository.findByFromTypeAndFromId(fromType, fromId);
    }

    public List<Invoice> getByToEntity(String toType, Long toId) {
        return invoiceRepository.findByToTypeAndToId(toType, toId);
    }

    public List<Invoice> getBySupplier(Long supplierId) {
        return invoiceRepository.findBySupplierId(supplierId);
    }

    public List<Invoice> getByDateRange(LocalDate from, LocalDate to) {
        return invoiceRepository.findByDateRange(from, to);
    }

    @Cacheable(value = "invoices")
    public List<Invoice> getAll() {
        return invoiceRepository.findAll();
    }

    public Invoice get(Long id) {
        return invoiceRepository.findByIdWithItems(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found: " + id));
    }

    @Caching(evict = {
        @CacheEvict(value = "invoices", allEntries = true),
        @CacheEvict(value = "quickBalances", allEntries = true),
        @CacheEvict(value = "supplierStatements", allEntries = true),
        @CacheEvict(value = "customerStatements", allEntries = true)
    })
    public void delete(Long id) {
        invoiceRepository.deleteById(id);
        invoiceRedisRepository.deleteById(id);
    }
}
