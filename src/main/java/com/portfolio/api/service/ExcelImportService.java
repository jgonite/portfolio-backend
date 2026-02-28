package com.portfolio.api.service;

import com.portfolio.api.dto.ImportResultDTO;
import com.portfolio.api.entity.*;
import com.portfolio.api.repository.AssetRepository;
import com.portfolio.api.repository.EventRepository;
import com.portfolio.api.repository.MovementRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Service
public class ExcelImportService {

    private static final Logger log = LoggerFactory.getLogger(ExcelImportService.class);

    private final AssetRepository assetRepository;
    private final MovementRepository movementRepository;
    private final EventRepository eventRepository;

    public ExcelImportService(AssetRepository assetRepository,
                              MovementRepository movementRepository,
                              EventRepository eventRepository) {
        this.assetRepository = assetRepository;
        this.movementRepository = movementRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public ImportResultDTO importMovements(MultipartFile file) {
        ImportResultDTO result = new ImportResultDTO();
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int totalRows = sheet.getLastRowNum();
            result.setTotalRows(totalRows);

            for (int i = 1; i <= totalRows; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    LocalDate date = extractDate(row.getCell(0));
                    String ticker = extractString(row.getCell(1));
                    String operation = extractString(row.getCell(2)).toUpperCase();
                    BigDecimal quantity = extractBigDecimal(row.getCell(3));
                    BigDecimal price = extractBigDecimal(row.getCell(4));

                    if (ticker == null || ticker.isBlank()) {
                        result.addError("Row " + (i + 1) + ": missing ticker");
                        continue;
                    }

                    Asset asset = assetRepository.findByTicker(ticker)
                            .orElseGet(() -> {
                                Asset newAsset = new Asset(ticker, ticker);
                                return assetRepository.save(newAsset);
                            });

                    Movement movement = new Movement();
                    movement.setAsset(asset);
                    movement.setMovementDate(date);
                    movement.setOperation(OperationType.valueOf(operation));
                    movement.setQuantity(quantity);
                    movement.setPrice(price);
                    movement.setSource("IMPORT");

                    movementRepository.save(movement);
                    result.incrementSuccess();

                } catch (Exception e) {
                    result.addError("Row " + (i + 1) + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Error importing movements file", e);
            result.addError("File error: " + e.getMessage());
        }
        return result;
    }

    @Transactional
    public ImportResultDTO importEvents(MultipartFile file) {
        ImportResultDTO result = new ImportResultDTO();
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int totalRows = sheet.getLastRowNum();
            result.setTotalRows(totalRows);

            for (int i = 1; i <= totalRows; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    LocalDate date = extractDate(row.getCell(0));
                    String ticker = extractString(row.getCell(1));
                    String eventTypeStr = extractString(row.getCell(2)).toUpperCase();
                    BigDecimal inplitSplitFactor = extractBigDecimalNullable(row.getCell(3));
                    BigDecimal bonificationQuantity = extractBigDecimalNullable(row.getCell(4));
                    BigDecimal dividendValue = extractBigDecimalNullable(row.getCell(5));

                    if (ticker == null || ticker.isBlank()) {
                        result.addError("Row " + (i + 1) + ": missing ticker");
                        continue;
                    }

                    Asset asset = assetRepository.findByTicker(ticker)
                            .orElseGet(() -> {
                                Asset newAsset = new Asset(ticker, ticker);
                                return assetRepository.save(newAsset);
                            });

                    EventType eventType = EventType.valueOf(eventTypeStr);

                    Event event = new Event();
                    event.setAsset(asset);
                    event.setEventDate(date);
                    event.setEventType(eventType);
                    event.setInplitSplitFactor(inplitSplitFactor);
                    event.setBonificationQuantity(bonificationQuantity);
                    event.setDividendValue(dividendValue);

                    Event savedEvent = eventRepository.save(event);

                    // Generate corresponding movements for bonifications and dividends
                    if (eventType == EventType.BONIFICATION && bonificationQuantity != null) {
                        Movement movement = new Movement();
                        movement.setAsset(asset);
                        movement.setMovementDate(date);
                        movement.setOperation(OperationType.BONIFICATION);
                        movement.setQuantity(bonificationQuantity);
                        movement.setPrice(BigDecimal.ZERO);
                        movement.setSource("EVENT");
                        movement.setEventId(savedEvent.getId());
                        movementRepository.save(movement);
                    }

                    if (eventType == EventType.DIVIDEND && dividendValue != null) {
                        Movement movement = new Movement();
                        movement.setAsset(asset);
                        movement.setMovementDate(date);
                        movement.setOperation(OperationType.DIVIDEND);
                        movement.setQuantity(BigDecimal.ONE);
                        movement.setPrice(dividendValue);
                        movement.setSource("EVENT");
                        movement.setEventId(savedEvent.getId());
                        movementRepository.save(movement);
                    }

                    result.incrementSuccess();

                } catch (Exception e) {
                    result.addError("Row " + (i + 1) + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Error importing events file", e);
            result.addError("File error: " + e.getMessage());
        }
        return result;
    }

    private LocalDate extractDate(Cell cell) {
        if (cell == null) throw new IllegalArgumentException("Date cell is empty");
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            Date date = cell.getDateCellValue();
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        String dateStr = extractString(cell);
        return LocalDate.parse(dateStr);
    }

    private String extractString(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((long) cell.getNumericCellValue());
        }
        return cell.toString().trim();
    }

    private BigDecimal extractBigDecimal(Cell cell) {
        if (cell == null) throw new IllegalArgumentException("Numeric cell is empty");
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        return new BigDecimal(cell.getStringCellValue().trim());
    }

    private BigDecimal extractBigDecimalNullable(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return BigDecimal.valueOf(cell.getNumericCellValue());
            }
            String value = cell.getStringCellValue().trim();
            if (value.isEmpty()) return null;
            return new BigDecimal(value);
        } catch (Exception e) {
            return null;
        }
    }
}
