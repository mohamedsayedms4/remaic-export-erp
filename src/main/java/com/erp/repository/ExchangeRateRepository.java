package com.erp.repository;

import com.erp.entity.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    Optional<ExchangeRate> findTopByFromCurrencyAndToCurrencyOrderByRateDateDesc(
            String fromCurrency, String toCurrency);

    Optional<ExchangeRate> findByFromCurrencyAndToCurrencyAndRateDate(
            String fromCurrency, String toCurrency, LocalDate rateDate);

    List<ExchangeRate> findByFromCurrencyAndToCurrencyOrderByRateDateDesc(
            String fromCurrency, String toCurrency);

    /**
     * Get the most recent rate entry for every (fromCurrency, toCurrency) pair.
     * Used to build the "current rates" snapshot quickly.
     */
    @Query("SELECT e FROM ExchangeRate e WHERE e.id IN (" +
           "  SELECT MAX(e2.id) FROM ExchangeRate e2 GROUP BY e2.fromCurrency, e2.toCurrency" +
           ")")
    List<ExchangeRate> findLatestForEachPair();
}
