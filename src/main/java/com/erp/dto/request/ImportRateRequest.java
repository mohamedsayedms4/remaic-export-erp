package com.erp.dto.request;

import lombok.Data;
import java.math.BigDecimal;

/**
 * Request to set today's exchange rates for import accounting.
 * Both values are "X units of currency = 1 EGP" expressed as:
 *   usdToEgp = how many EGP per 1 USD  (e.g. 50.25)
 *   rmbToEgp = how many EGP per 1 RMB  (e.g. 6.87)
 */
@Data
public class ImportRateRequest {
    private BigDecimal usdToEgp;
    private BigDecimal rmbToEgp;
    private String notes;
}
