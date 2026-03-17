package com.erp.service;

import com.erp.dto.response.CurrentRatesResponse;
import com.erp.entity.ExchangeRate;
import com.erp.repository.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final org.springframework.messaging.simp.SimpMessagingTemplate messagingTemplate;

    // ─────────────────────────────────────────────
    // Basic CRUD
    // ─────────────────────────────────────────────

    @Caching(evict = {
        @CacheEvict(value = "exchangeRates", allEntries = true),
        @CacheEvict(value = "supplierStatements", allEntries = true),
        @CacheEvict(value = "customerStatements", allEntries = true)
    })
    public ExchangeRate save(String fromCurrency, String toCurrency, BigDecimal rate,
                             LocalDate date, String notes) {
        ExchangeRate saved = exchangeRateRepository.save(ExchangeRate.builder()
                .fromCurrency(fromCurrency)
                .toCurrency(toCurrency)
                .rate(rate)
                .rateDate(date)
                .notes(notes)
                .build());
        broadcastRates();
        return saved;
    }

    /**
     * Save (or update) today's rates for USD and RMB in one call.
     * If a record already exists for today's date it is updated; otherwise a new one is created.
     */
    @Caching(evict = {
        @CacheEvict(value = "exchangeRates", allEntries = true),
        @CacheEvict(value = "supplierStatements", allEntries = true),
        @CacheEvict(value = "customerStatements", allEntries = true)
    })
    public void saveRatesForToday(BigDecimal usdToEgp, BigDecimal rmbToEgp, String notes) {
        LocalDate today = LocalDate.now();
        upsertRate("USD", "EGP", usdToEgp, today, notes);
        upsertRate("RMB", "EGP", rmbToEgp, today, notes);
        broadcastRates();
    }

    private void broadcastRates() {
        try {
            // Ensure DB changes are flushed before broadcasting
            exchangeRateRepository.flush();
            System.out.println("📺 Broadcasting exchange rates via WebSocket...");
            
            // Fetch fresh data explicitly to avoid sending old cached data
            CurrentRatesResponse rates = fetchCurrentRates();
            messagingTemplate.convertAndSend("/topic/rates", rates);
            System.out.println("✅ Broadcast sent to /topic/rates");
        } catch (Exception e) {
            System.err.println("❌ Failed to broadcast exchange rates: " + e.getMessage());
        }
    }

    private CurrentRatesResponse fetchCurrentRates() {
        ExchangeRate usdRate = exchangeRateRepository
                .findTopByFromCurrencyAndToCurrencyOrderByRateDateDesc("USD", "EGP")
                .orElse(null);
        ExchangeRate rmbRate = exchangeRateRepository
                .findTopByFromCurrencyAndToCurrencyOrderByRateDateDesc("RMB", "EGP")
                .orElse(null);

        return CurrentRatesResponse.builder()
                .egpRate(BigDecimal.ONE)
                .usdToEgp(usdRate != null ? usdRate.getRate() : BigDecimal.ONE)
                .rmbToEgp(rmbRate != null ? rmbRate.getRate() : BigDecimal.ONE)
                .usdRateDate(usdRate != null ? usdRate.getRateDate() : null)
                .rmbRateDate(rmbRate != null ? rmbRate.getRateDate() : null)
                .build();
    }

    private void upsertRate(String from, String to, BigDecimal rate, LocalDate date, String notes) {
        ExchangeRate existing = exchangeRateRepository
                .findByFromCurrencyAndToCurrencyAndRateDate(from, to, date)
                .orElse(null);
        if (existing != null) {
            existing.setRate(rate);
            if (notes != null) existing.setNotes(notes);
            exchangeRateRepository.save(existing);
        } else {
            savedWithoutBroadcast(from, to, rate, date, notes);
        }
    }

    private void savedWithoutBroadcast(String from, String to, BigDecimal rate, LocalDate date, String notes) {
        exchangeRateRepository.save(ExchangeRate.builder()
                .fromCurrency(from)
                .toCurrency(to)
                .rate(rate)
                .rateDate(date)
                .notes(notes)
                .build());
    }

    // ─────────────────────────────────────────────
    // Rate Queries
    // ─────────────────────────────────────────────

    /**
     * Get latest EGP rate for a currency.
     * Returns 1.0 if the currency IS EGP or no rate found.
     */
    public BigDecimal getLatestRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) return BigDecimal.ONE;
        return exchangeRateRepository
                .findTopByFromCurrencyAndToCurrencyOrderByRateDateDesc(fromCurrency, toCurrency)
                .map(ExchangeRate::getRate)
                .orElse(BigDecimal.ONE);
    }

    /**
     * Returns a snapshot of the current rates for EGP, USD, and RMB.
     * Used by the import accounting module and the frontend.
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "exchangeRates")
    public CurrentRatesResponse getCurrentRates() {
        ExchangeRate usdRate = exchangeRateRepository
                .findTopByFromCurrencyAndToCurrencyOrderByRateDateDesc("USD", "EGP")
                .orElse(null);
        ExchangeRate rmbRate = exchangeRateRepository
                .findTopByFromCurrencyAndToCurrencyOrderByRateDateDesc("RMB", "EGP")
                .orElse(null);

        return CurrentRatesResponse.builder()
                .egpRate(BigDecimal.ONE)
                .usdToEgp(usdRate != null ? usdRate.getRate() : BigDecimal.ONE)
                .rmbToEgp(rmbRate != null ? rmbRate.getRate() : BigDecimal.ONE)
                .usdRateDate(usdRate != null ? usdRate.getRateDate() : null)
                .rmbRateDate(rmbRate != null ? rmbRate.getRateDate() : null)
                .build();
    }

    /**
     * Convert an amount from one currency to another using current rates.
     *   Supported: EGP, USD, RMB
     */
    @Transactional(readOnly = true)
    public BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) return amount;

        BigDecimal usdRate = getLatestRate("USD", "EGP");
        BigDecimal rmbRate = getLatestRate("RMB", "EGP");

        // Convert source → EGP first
        BigDecimal amountInEGP;
        switch (fromCurrency) {
            case "EGP" -> amountInEGP = amount;
            case "USD" -> amountInEGP = amount.multiply(usdRate);
            case "RMB" -> amountInEGP = amount.multiply(rmbRate);
            default    -> amountInEGP = amount;
        }

        // Convert EGP → target
        return switch (toCurrency) {
            case "EGP" -> amountInEGP;
            case "USD" -> usdRate.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO
                    : amountInEGP.divide(usdRate, 4, RoundingMode.HALF_UP);
            case "RMB" -> rmbRate.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO
                    : amountInEGP.divide(rmbRate, 4, RoundingMode.HALF_UP);
            default    -> amountInEGP;
        };
    }

    // ─────────────────────────────────────────────
    // History
    // ─────────────────────────────────────────────

    public List<ExchangeRate> getHistory(String fromCurrency, String toCurrency) {
        return exchangeRateRepository
                .findByFromCurrencyAndToCurrencyOrderByRateDateDesc(fromCurrency, toCurrency);
    }

    public List<ExchangeRate> getAll() {
        return exchangeRateRepository.findAll();
    }
}

