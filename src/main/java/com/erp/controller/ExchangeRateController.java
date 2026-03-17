package com.erp.controller;

import com.erp.dto.request.ImportRateRequest;
import com.erp.dto.response.CurrentRatesResponse;
import com.erp.entity.ExchangeRate;
import com.erp.service.ExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/exchange-rates")
@RequiredArgsConstructor
@Tag(name = "Exchange Rates", description = "EGP / USD / RMB daily exchange rates for imports")
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    // ── Read ──────────────────────────────────────────────────

    @GetMapping
    @Operation(summary = "Get full history of all exchange rates")
    public ResponseEntity<List<ExchangeRate>> getAll() {
        return ResponseEntity.ok(exchangeRateService.getAll());
    }

    @GetMapping("/current")
    @Operation(summary = "Get current rates snapshot: USD→EGP and RMB→EGP (latest entered)")
    public ResponseEntity<CurrentRatesResponse> getCurrent() {
        return ResponseEntity.ok(exchangeRateService.getCurrentRates());
    }

    @GetMapping("/latest")
    @Operation(summary = "Get latest rate for a specific pair (e.g. from=USD&to=EGP)")
    public ResponseEntity<BigDecimal> getLatest(@RequestParam String from,
                                                @RequestParam String to) {
        return ResponseEntity.ok(exchangeRateService.getLatestRate(from, to));
    }

    @GetMapping("/history")
    @Operation(summary = "Get full rate history for a currency pair")
    public ResponseEntity<List<ExchangeRate>> getHistory(@RequestParam String from,
                                                          @RequestParam String to) {
        return ResponseEntity.ok(exchangeRateService.getHistory(from, to));
    }

    // ── Write ─────────────────────────────────────────────────

    @PostMapping("/set-today")
    @Operation(summary = "Set today's USD and RMB rates in one call — used for manual daily entry",
               description = "Example: { \"usdToEgp\": 50.25, \"rmbToEgp\": 6.87, \"notes\": \"اليوم\" }")
    public ResponseEntity<CurrentRatesResponse> setToday(@RequestBody ImportRateRequest request) {
        exchangeRateService.saveRatesForToday(request.getUsdToEgp(), request.getRmbToEgp(), request.getNotes());
        return ResponseEntity.ok(exchangeRateService.getCurrentRates());
    }

    @PostMapping
    @Operation(summary = "Add a single exchange rate entry (fromCurrency, toCurrency, rate, rateDate)")
    public ResponseEntity<ExchangeRate> save(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(exchangeRateService.save(
                body.get("fromCurrency").toString(),
                body.get("toCurrency").toString(),
                new BigDecimal(body.get("rate").toString()),
                body.containsKey("rateDate") ? LocalDate.parse(body.get("rateDate").toString()) : LocalDate.now(),
                body.containsKey("notes") ? body.get("notes").toString() : null));
    }
}

