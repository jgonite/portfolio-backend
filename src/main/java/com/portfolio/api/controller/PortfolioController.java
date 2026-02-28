package com.portfolio.api.controller;

import com.portfolio.api.dto.PortfolioPositionDTO;
import com.portfolio.api.dto.PortfolioSummaryDTO;
import com.portfolio.api.service.PortfolioCalculationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private final PortfolioCalculationService portfolioCalculationService;

    public PortfolioController(PortfolioCalculationService portfolioCalculationService) {
        this.portfolioCalculationService = portfolioCalculationService;
    }

    @GetMapping("/summary")
    public ResponseEntity<PortfolioSummaryDTO> getCurrentSummary() {
        PortfolioSummaryDTO summary = portfolioCalculationService.getCurrentPortfolioSummary();
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/history")
    public ResponseEntity<List<PortfolioSummaryDTO>> getPortfolioHistory() {
        List<PortfolioSummaryDTO> history = portfolioCalculationService.getPortfolioHistory();
        return ResponseEntity.ok(history);
    }

    @GetMapping("/positions")
    public ResponseEntity<List<PortfolioPositionDTO>> getLatestPositions() {
        List<PortfolioPositionDTO> positions = portfolioCalculationService.getLatestPositions();
        return ResponseEntity.ok(positions);
    }

    @GetMapping("/positions/{ticker}")
    public ResponseEntity<List<PortfolioPositionDTO>> getAssetHistory(@PathVariable String ticker) {
        List<PortfolioPositionDTO> history = portfolioCalculationService.getAssetPositionHistory(ticker);
        return ResponseEntity.ok(history);
    }

    @PostMapping("/recalculate")
    public ResponseEntity<String> recalculate() {
        portfolioCalculationService.recalculateAll();
        return ResponseEntity.ok("Portfolio recalculated successfully");
    }
}
