package com.erp.service;

import com.erp.dto.response.ImportAccountingSummary;
import com.erp.dto.response.ImportAccountingSummary.ItemLine;
import com.erp.entity.Invoice;
import com.erp.entity.InvoiceItem;
import com.erp.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Import Accounting Service
 * Provides accounting summaries for IMPORT-type invoices with
 * full multi-currency breakdown: EGP / USD / RMB.
 * Exchange rates used = the rates stored in the invoice at creation time.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ImportAccountingService {

    private final InvoiceRepository invoiceRepository;
    private final ExchangeRateService exchangeRateService;

    // ─────────────────────────────────────────────────────────────
    // Single Invoice Summary
    // ─────────────────────────────────────────────────────────────

    /**
     * Returns a full accounting breakdown for a single import invoice.
     * All three currencies are computed from the exchange rate frozen in the invoice.
     */
    public ImportAccountingSummary getInvoiceSummary(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found: " + invoiceId));

        return buildSummary(invoice);
    }

    // ─────────────────────────────────────────────────────────────
    // Importer Report (list of invoices)
    // ─────────────────────────────────────────────────────────────

    /**
     * Returns accounting summaries for all IMPORT invoices belonging to an importer,
     * optionally filtered by date range.
     */
    public List<ImportAccountingSummary> getImportReport(Long importerId,
                                                          LocalDate from, LocalDate to) {
        // Query invoices where the IMPORTER entity is the owner (ownerType=IMPORTER, ownerId=importerId)
        List<Invoice> invoices = invoiceRepository.findByFromTypeAndFromId("IMPORTER", importerId)
                .stream()
                .filter(inv -> "IMPORT".equals(inv.getType()))
                .filter(inv -> isInRange(inv.getInvoiceDate(), from, to))
                .collect(Collectors.toList());


        return invoices.stream()
                .map(this::buildSummary)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────
    // Core Builder
    // ─────────────────────────────────────────────────────────────

    private ImportAccountingSummary buildSummary(Invoice invoice) {
        // Rate stored in invoice (in EGP per 1 unit of invoice currency)
        BigDecimal invoiceCurrencyToEgp = invoice.getExchangeRateToEGP();

        // Current USD and RMB rates (for cross-currency display)
        BigDecimal usdToEgp = exchangeRateService.getLatestRate("USD", "EGP");
        BigDecimal rmbToEgp = exchangeRateService.getLatestRate("RMB", "EGP");

        // Build item lines
        List<ItemLine> itemLines = invoice.getItems().stream().map(item ->
                buildItemLine(item, invoice.getCurrency(), invoiceCurrencyToEgp, usdToEgp, rmbToEgp)
        ).collect(Collectors.toList());

        // Invoice-level totals
        BigDecimal totalOriginal = invoice.getTotalAmount() != null
                ? invoice.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal totalEGP = invoice.getTotalAmountEGP() != null
                ? invoice.getTotalAmountEGP()
                : totalOriginal.multiply(invoiceCurrencyToEgp);

        BigDecimal totalUSD = safeDiv(totalEGP, usdToEgp);
        BigDecimal totalRMB = safeDiv(totalEGP, rmbToEgp);

        BigDecimal discountEGP = invoice.getTotalDiscount() != null
                ? invoice.getTotalDiscount().multiply(invoiceCurrencyToEgp)
                : BigDecimal.ZERO;

        return ImportAccountingSummary.builder()
                .invoiceId(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .invoiceDate(invoice.getInvoiceDate())
                .status(invoice.getStatus().name())
                .paymentMethod(invoice.getPaymentMethod())
                .originalCurrency(invoice.getCurrency())
                .usdToEgpRate(usdToEgp)
                .rmbToEgpRate(rmbToEgp)
                .totalEGP(totalEGP.setScale(2, RoundingMode.HALF_UP))
                .totalUSD(totalUSD.setScale(4, RoundingMode.HALF_UP))
                .totalRMB(totalRMB.setScale(4, RoundingMode.HALF_UP))
                .totalDiscountEGP(discountEGP.setScale(2, RoundingMode.HALF_UP))
                .items(itemLines)
                .build();
    }

    private ItemLine buildItemLine(InvoiceItem item, String invoiceCurrency,
                                   BigDecimal invoiceCurrencyToEgp,
                                   BigDecimal usdToEgp, BigDecimal rmbToEgp) {

        BigDecimal unitOrig   = item.getUnitPrice()  != null ? item.getUnitPrice()  : BigDecimal.ZERO;
        BigDecimal subOrig    = item.getSubtotal()   != null ? item.getSubtotal()   : BigDecimal.ZERO;
        BigDecimal subEGP     = item.getSubtotalEGP()!= null ? item.getSubtotalEGP(): subOrig.multiply(invoiceCurrencyToEgp);

        BigDecimal unitEGP    = unitOrig.multiply(invoiceCurrencyToEgp);
        BigDecimal unitUSD    = safeDiv(unitEGP, usdToEgp);
        BigDecimal unitRMB    = safeDiv(unitEGP, rmbToEgp);

        BigDecimal subUSD     = safeDiv(subEGP, usdToEgp);
        BigDecimal subRMB     = safeDiv(subEGP, rmbToEgp);

        return ItemLine.builder()
                .productName(item.getProduct() != null ? item.getProduct().getName() : "—")
                .productSku(item.getProduct()  != null ? item.getProduct().getSku()  : null)
                .unit(item.getProduct()        != null ? item.getProduct().getUnit() : null)
                .quantity(item.getQuantity())
                .unitPriceOriginal(unitOrig.setScale(4, RoundingMode.HALF_UP))
                .unitPriceEGP(unitEGP.setScale(2, RoundingMode.HALF_UP))
                .unitPriceUSD(unitUSD.setScale(4, RoundingMode.HALF_UP))
                .unitPriceRMB(unitRMB.setScale(4, RoundingMode.HALF_UP))
                .subtotalOriginal(subOrig.setScale(4, RoundingMode.HALF_UP))
                .subtotalEGP(subEGP.setScale(2, RoundingMode.HALF_UP))
                .subtotalUSD(subUSD.setScale(4, RoundingMode.HALF_UP))
                .subtotalRMB(subRMB.setScale(4, RoundingMode.HALF_UP))
                .build();
    }

    // ─────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────

    private BigDecimal safeDiv(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.compareTo(BigDecimal.ZERO) == 0)
            return BigDecimal.ZERO;
        return numerator.divide(denominator, 6, RoundingMode.HALF_UP);
    }

    private boolean isInRange(LocalDate date, LocalDate from, LocalDate to) {
        if (date == null) return false;
        if (from != null && date.isBefore(from)) return false;
        if (to   != null && date.isAfter(to))    return false;
        return true;
    }
}
