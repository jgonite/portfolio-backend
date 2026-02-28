package com.portfolio.api.controller;

import com.portfolio.api.service.PriceFetchService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/prices")
public class PriceController {

    private final PriceFetchService priceFetchService;

    public PriceController(PriceFetchService priceFetchService) {
        this.priceFetchService = priceFetchService;
    }

    @PostMapping("/fetch")
    public ResponseEntity<String> fetchMissingPrices() {
        priceFetchService.fetchMissingPrices();
        return ResponseEntity.ok("Price fetch triggered");
    }

    @PostMapping("/fetch/{ticker}")
    public ResponseEntity<String> fetchPricesForAsset(
            @PathVariable String ticker,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        priceFetchService.fetchPricesForAsset(ticker, startDate, endDate);
        return ResponseEntity.ok("Price fetch triggered for " + ticker);
    }
}
