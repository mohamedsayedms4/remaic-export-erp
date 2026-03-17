package com.erp.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Accounting summary for an import invoice — shows amounts in EGP, USD, and RMB.
 */
@Data
@Builder
public class ImportAccountingSummary {

    private Long invoiceId;
    private String invoiceNumber;
    private LocalDate invoiceDate;
    private String supplierName;
    private String status;
    private String paymentMethod;

    // Original currency used in the invoice
    private String originalCurrency;

    // Exchange rates used at invoice time
    private BigDecimal usdToEgpRate;
    private BigDecimal rmbToEgpRate;

    // Totals in all 3 currencies
    private BigDecimal totalEGP;     // مبلغ بالجنيه المصري
    private BigDecimal totalUSD;     // مبلغ بالدولار
    private BigDecimal totalRMB;     // مبلغ بالريمبي

    // Discount in EGP
    private BigDecimal totalDiscountEGP;

    // Line items breakdown
    private List<ItemLine> items;

    @Data
    @Builder
    public static class ItemLine {
        private String productName;
        private String productSku;
        private Integer quantity;
        private String unit;

        private BigDecimal unitPriceOriginal;   // السعر بالعملة الأصلية للفاتورة
        private BigDecimal unitPriceEGP;
        private BigDecimal unitPriceUSD;
        private BigDecimal unitPriceRMB;

        private BigDecimal subtotalOriginal;
        private BigDecimal subtotalEGP;
        private BigDecimal subtotalUSD;
        private BigDecimal subtotalRMB;
    }
}
