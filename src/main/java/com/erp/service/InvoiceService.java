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

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.Optional;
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
    private final ImporterRepository importerRepository;
    private final WarehouseRepository warehouseRepository;
    private final RetailStoreRepository retailStoreRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;

    @Caching(evict = {
        @CacheEvict(value = "invoices", allEntries = true),
        @CacheEvict(value = "quickBalances", allEntries = true),
        @CacheEvict(value = "supplierStatements", allEntries = true),
        @CacheEvict(value = "customerStatements", allEntries = true)
    })
    public Invoice create(String invoiceNumber, LocalDate date, String type,
                          String fromType, Long fromId,
                          String toType, Long toId, Long supplierId, Long customerId, String customerName,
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

        // Resolve names for denormalization (better for printing/history)
        if (supplierId != null) {
            supplierRepository.findById(supplierId).ifPresent(s -> invoice.setSupplierName(s.getName()));
        }
        if (customerName != null && !customerName.isBlank()) {
            invoice.setCustomerName(customerName);
        } else if (customerId != null) {
            customerRepository.findById(customerId).ifPresent(c -> invoice.setCustomerName(c.getName()));
        }
        if (fromType != null && fromId != null) {
            invoice.setFromName(resolveEntityName(fromType, fromId));
        }
        if (toType != null && toId != null) {
            invoice.setToName(resolveEntityName(toType, toId));
        }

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
            BigDecimal remainingBefore = inv.getTotalAmount().subtract(inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO);
            if (paidAmount.compareTo(remainingBefore) > 0) {
                throw new RuntimeException("Payment exceeds remaining invoice amount");
            }
            
            // accumulate paid amount
            BigDecimal newPaid = (inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO).add(paidAmount);
            inv.setPaidAmount(newPaid);
            
            if (newPaid.compareTo(inv.getTotalAmount()) >= 0) {
                newStatus = InvoiceStatus.PAID;
                inv.setStatus(newStatus);
            }

            Optional<Debt> existingDebt = debtService.getByInvoiceId(inv.getId());
            if (existingDebt.isPresent()) {
                debtService.pay(existingDebt.get().getId(), paidAmount, inv.getCurrency(), "CASH", LocalDate.now(), "Partial payment for " + inv.getInvoiceNumber(), true);
            } else {
                BigDecimal debtAmount = inv.getTotalAmount().subtract(newPaid);
                if (debtAmount.compareTo(BigDecimal.ZERO) >= 0) {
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
    }
        
        Invoice saved = invoiceRepository.save(inv);
        invoiceRedisRepository.save(saved);
        return saved;
    }

    public List<Invoice> getByFromEntity(String fromType, Long fromId) {
        return invoiceRepository.findByFromTypeAndFromId(fromType, fromId);
    }
    public Page<Invoice> getByFromEntity(String fromType, Long fromId, Pageable pageable) {
        return invoiceRepository.findByFromTypeAndFromId(fromType, fromId, pageable);
    }

    public List<Invoice> getByToEntity(String toType, Long toId) {
        return invoiceRepository.findByToTypeAndToId(toType, toId);
    }
    public Page<Invoice> getByToEntity(String toType, Long toId, Pageable pageable) {
        return invoiceRepository.findByToTypeAndToId(toType, toId, pageable);
    }

    public List<Invoice> getBySupplier(Long supplierId) {
        return invoiceRepository.findBySupplierId(supplierId);
    }
    public Page<Invoice> getBySupplier(Long supplierId, Pageable pageable) {
        return invoiceRepository.findBySupplierId(supplierId, pageable);
    }

    public List<Invoice> getByDateRange(LocalDate from, LocalDate to) {
        return invoiceRepository.findByDateRange(from, to);
    }
    public Page<Invoice> getByDateRange(LocalDate from, LocalDate to, Pageable pageable) {
        return invoiceRepository.findByDateRange(from, to, pageable);
    }

    @Cacheable(value = "invoices")
    public List<Invoice> getAll() {
        return invoiceRepository.findAll();
    }
    public Page<Invoice> getAll(Pageable pageable) {
        return invoiceRepository.findAll(pageable);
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

    private String resolveEntityName(String type, Long id) {
        if (type == null || id == null) return null;
        try {
            return switch (type.toUpperCase()) {
                case "IMPORTER" -> importerRepository.findById(id).map(com.erp.entity.Importer::getName).orElse(null);
                case "WAREHOUSE" -> warehouseRepository.findById(id).map(com.erp.entity.Warehouse::getName).orElse(null);
                case "RETAIL", "RETAIL_STORE" -> retailStoreRepository.findById(id).map(com.erp.entity.RetailStore::getName).orElse(null);
                default -> null;
            };
        } catch (Exception e) {
            log.warn("Failed to resolve name for {}:{}", type, id);
            return null;
        }
    }
}
