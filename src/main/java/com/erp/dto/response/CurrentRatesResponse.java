package com.erp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Current exchange rates for the import accounting system.
 * EGP is always the base currency (= 1).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrentRatesResponse {

    private BigDecimal egpRate;      // always 1.0
    private BigDecimal usdToEgp;     // e.g. 50.25 EGP per 1 USD
    private BigDecimal rmbToEgp;     // e.g. 6.87 EGP per 1 RMB

    // Rates effective date
    private LocalDate usdRateDate;
    private LocalDate rmbRateDate;

    // Helper: convert any amount to others
    // used by frontend to show live equivalents
}
