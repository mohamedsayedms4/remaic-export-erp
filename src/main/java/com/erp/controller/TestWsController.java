package com.erp.controller;

import com.erp.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test-ws")
@RequiredArgsConstructor
public class TestWsController {

    private final ExchangeRateService exchangeRateService;

    @PostMapping("/broadcast")
    public String triggerBroadcast() {
        exchangeRateService.saveRatesForToday(
            new java.math.BigDecimal("50.00"), 
            new java.math.BigDecimal("7.00"), 
            "Test WebSocket Broadcast"
        );
        return "Broadcast triggered";
    }
}
