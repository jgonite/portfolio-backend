package com.portfolio.api.controller;

import com.portfolio.api.dto.ImportResultDTO;
import com.portfolio.api.service.ExcelImportService;
import com.portfolio.api.service.PortfolioCalculationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/import")
public class ImportController {

    private static final Logger log = LoggerFactory.getLogger(ImportController.class);

    private final ExcelImportService excelImportService;
    private final PortfolioCalculationService portfolioCalculationService;

    public ImportController(ExcelImportService excelImportService,
                           PortfolioCalculationService portfolioCalculationService) {
        this.excelImportService = excelImportService;
        this.portfolioCalculationService = portfolioCalculationService;
    }

    @PostMapping("/movements")
    public ResponseEntity<ImportResultDTO> importMovements(@RequestParam("file") MultipartFile file) {
        log.info("Importing movements file: {}", file.getOriginalFilename());
        ImportResultDTO result = excelImportService.importMovements(file);

        // Trigger portfolio recalculation after import
        try {
            portfolioCalculationService.recalculateAll();
        } catch (Exception e) {
            log.error("Error recalculating portfolio after movements import", e);
            result.addError("Portfolio recalculation failed: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/events")
    public ResponseEntity<ImportResultDTO> importEvents(@RequestParam("file") MultipartFile file) {
        log.info("Importing events file: {}", file.getOriginalFilename());
        ImportResultDTO result = excelImportService.importEvents(file);

        // Trigger portfolio recalculation after import
        try {
            portfolioCalculationService.recalculateAll();
        } catch (Exception e) {
            log.error("Error recalculating portfolio after events import", e);
            result.addError("Portfolio recalculation failed: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }
}
