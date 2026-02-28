package com.portfolio.api.service;

import com.portfolio.api.dto.PortfolioPositionDTO;
import com.portfolio.api.dto.PortfolioSummaryDTO;
import com.portfolio.api.entity.*;
import com.portfolio.api.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PortfolioCalculationService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioCalculationService.class);
    private static final BigDecimal INITIAL_QUOTA_VALUE = BigDecimal.TEN;
    private static final MathContext MC = new MathContext(18, RoundingMode.HALF_UP);
    private static final int SCALE = 8;

    private final MovementRepository movementRepository;
    private final EventRepository eventRepository;
    private final DailyPriceRepository dailyPriceRepository;
    private final PortfolioPositionRepository portfolioPositionRepository;
    private final PortfolioSummaryRepository portfolioSummaryRepository;
    private final AssetRepository assetRepository;

    public PortfolioCalculationService(MovementRepository movementRepository,
                                       EventRepository eventRepository,
                                       DailyPriceRepository dailyPriceRepository,
                                       PortfolioPositionRepository portfolioPositionRepository,
                                       PortfolioSummaryRepository portfolioSummaryRepository,
                                       AssetRepository assetRepository) {
        this.movementRepository = movementRepository;
        this.eventRepository = eventRepository;
        this.dailyPriceRepository = dailyPriceRepository;
        this.portfolioPositionRepository = portfolioPositionRepository;
        this.portfolioSummaryRepository = portfolioSummaryRepository;
        this.assetRepository = assetRepository;
    }

    /**
     * Recalculate all portfolio positions from scratch based on movements, events, and prices.
     */
    @Transactional
    public void recalculateAll() {
        log.info("Starting full portfolio recalculation...");

        // Get all assets that have movements
        List<Asset> assets = movementRepository.findDistinctAssets();
        if (assets.isEmpty()) {
            log.info("No assets found in portfolio");
            return;
        }

        // Get the date range we need to calculate
        List<Movement> allMovements = movementRepository.findAllByOrderByMovementDateAsc();
        if (allMovements.isEmpty()) return;

        LocalDate startDate = allMovements.get(0).getMovementDate();
        LocalDate endDate = LocalDate.now();

        // Calculate positions for each asset
        for (Asset asset : assets) {
            recalculateAsset(asset, startDate, endDate);
        }

        // Calculate portfolio summary
        recalculatePortfolioSummary(startDate, endDate);

        log.info("Portfolio recalculation complete.");
    }

    /**
     * Recalculate positions for a single asset.
     */
    @Transactional
    public void recalculateAsset(Asset asset, LocalDate startDate, LocalDate endDate) {
        log.info("Recalculating positions for {} from {} to {}", asset.getTicker(), startDate, endDate);

        // Delete existing positions for this asset from startDate onwards
        portfolioPositionRepository.deleteByAssetAndPositionDateGreaterThanEqual(asset, startDate);

        // Get movements for this asset sorted by date
        List<Movement> movements = movementRepository.findByAssetOrderByMovementDateAsc(asset);
        List<Event> events = eventRepository.findByAssetOrderByEventDateAsc(asset);

        // Build a day-by-day map of movements and events
        Map<LocalDate, List<Movement>> movementsByDate = movements.stream()
                .collect(Collectors.groupingBy(Movement::getMovementDate));
        Map<LocalDate, List<Event>> eventsByDate = events.stream()
                .collect(Collectors.groupingBy(Event::getEventDate));

        // State tracking
        BigDecimal currentQuantity = BigDecimal.ZERO;
        BigDecimal quotaValue = null;  // null means position not yet started
        BigDecimal quotaQuantity = BigDecimal.ZERO;
        BigDecimal cumulativeGrossReturn = BigDecimal.ZERO;
        BigDecimal previousPrice = null;

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            List<Movement> dayMovements = movementsByDate.getOrDefault(current, Collections.emptyList());
            List<Event> dayEvents = eventsByDate.getOrDefault(current, Collections.emptyList());

            // Get today's close price
            BigDecimal todayPrice = getClosePrice(asset, current);

            // Process split/inplit events first (they affect quantities)
            for (Event event : dayEvents) {
                if (event.getEventType() == EventType.SPLIT && event.getInplitSplitFactor() != null) {
                    BigDecimal factor = event.getInplitSplitFactor();
                    if (currentQuantity.compareTo(BigDecimal.ZERO) > 0) {
                        // Split: quantity increases by factor, price decreases by factor
                        currentQuantity = currentQuantity.multiply(factor, MC);
                        if (previousPrice != null) {
                            previousPrice = previousPrice.divide(factor, SCALE, RoundingMode.HALF_UP);
                        }
                        // Quota value and quantity remain unchanged (total value is preserved)
                    }
                } else if (event.getEventType() == EventType.INPLIT && event.getInplitSplitFactor() != null) {
                    BigDecimal factor = event.getInplitSplitFactor();
                    if (currentQuantity.compareTo(BigDecimal.ZERO) > 0) {
                        // Inplit: quantity decreases by factor, price increases by factor
                        currentQuantity = currentQuantity.divide(factor, SCALE, RoundingMode.HALF_UP);
                        if (previousPrice != null) {
                            previousPrice = previousPrice.multiply(factor, MC);
                        }
                        // Quota value and quantity remain unchanged (total value is preserved)
                    }
                }
            }

            // Apply price variation to quota value (before processing today's movements)
            if (quotaValue != null && todayPrice != null && previousPrice != null
                    && previousPrice.compareTo(BigDecimal.ZERO) > 0
                    && currentQuantity.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal priceRatio = todayPrice.divide(previousPrice, SCALE, RoundingMode.HALF_UP);
                quotaValue = quotaValue.multiply(priceRatio, MC);
            }

            // Process dividend events - they contribute to quota value (real return)
            for (Event event : dayEvents) {
                if (event.getEventType() == EventType.DIVIDEND && event.getDividendValue() != null) {
                    if (quotaValue != null && currentQuantity.compareTo(BigDecimal.ZERO) > 0
                            && todayPrice != null && todayPrice.compareTo(BigDecimal.ZERO) > 0) {
                        // Dividend per share adds to the return
                        BigDecimal dividendPerShare = event.getDividendValue();
                        BigDecimal dividendRatio = dividendPerShare.divide(todayPrice, SCALE, RoundingMode.HALF_UP);
                        quotaValue = quotaValue.multiply(BigDecimal.ONE.add(dividendRatio), MC);
                    }
                }
            }

            // Process buy/sell movements
            for (Movement movement : dayMovements) {
                BigDecimal movementPrice = movement.getPrice();
                BigDecimal movementQty = movement.getQuantity();

                switch (movement.getOperation()) {
                    case BUY:
                        if (quotaValue == null) {
                            // First buy: initialize quota system
                            quotaValue = INITIAL_QUOTA_VALUE;
                            BigDecimal investedAmount = movementQty.multiply(movementPrice, MC);
                            quotaQuantity = investedAmount.divide(quotaValue, SCALE, RoundingMode.HALF_UP);
                        } else {
                            // Subsequent buy: add quotas at current quota value
                            BigDecimal investedAmount = movementQty.multiply(movementPrice, MC);
                            BigDecimal newQuotas = investedAmount.divide(quotaValue, SCALE, RoundingMode.HALF_UP);
                            quotaQuantity = quotaQuantity.add(newQuotas);
                        }
                        currentQuantity = currentQuantity.add(movementQty);
                        break;

                    case SELL:
                        if (quotaValue != null && quotaQuantity.compareTo(BigDecimal.ZERO) > 0) {
                            // Sell: remove quotas at current quota value
                            BigDecimal soldAmount = movementQty.multiply(movementPrice, MC);
                            BigDecimal removedQuotas = soldAmount.divide(quotaValue, SCALE, RoundingMode.HALF_UP);
                            quotaQuantity = quotaQuantity.subtract(removedQuotas);
                            if (quotaQuantity.compareTo(BigDecimal.ZERO) < 0) {
                                quotaQuantity = BigDecimal.ZERO;
                            }
                        }
                        currentQuantity = currentQuantity.subtract(movementQty);
                        if (currentQuantity.compareTo(BigDecimal.ZERO) < 0) {
                            currentQuantity = BigDecimal.ZERO;
                        }
                        break;

                    case BONIFICATION:
                        // Bonification: receive shares for free - quantity increases, total value stays
                        // This is like a split at the individual level
                        if (currentQuantity.compareTo(BigDecimal.ZERO) > 0 && todayPrice != null) {
                            // Total value before = currentQuantity * todayPrice
                            // Total value after  = (currentQuantity + bonQty) * adjustedPrice
                            // We keep quota value unchanged (no real return from bonification)
                            currentQuantity = currentQuantity.add(movementQty);
                        } else {
                            currentQuantity = currentQuantity.add(movementQty);
                        }
                        break;

                    case DIVIDEND:
                        // Already handled in event processing above
                        // The movement is just for auditing
                        break;
                }
            }

            // Save position if we have an active position
            if (quotaValue != null && currentQuantity.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal marketValue = todayPrice != null
                        ? currentQuantity.multiply(todayPrice, MC)
                        : null;

                BigDecimal dailyGross = BigDecimal.ZERO;
                if (todayPrice != null && previousPrice != null
                        && previousPrice.compareTo(BigDecimal.ZERO) > 0) {
                    // Daily gross return = quantity * (todayPrice - previousPrice)
                    dailyGross = currentQuantity.multiply(
                            todayPrice.subtract(previousPrice), MC);
                }
                cumulativeGrossReturn = cumulativeGrossReturn.add(dailyGross);

                BigDecimal returnPct = quotaValue.divide(INITIAL_QUOTA_VALUE, SCALE, RoundingMode.HALF_UP)
                        .subtract(BigDecimal.ONE)
                        .multiply(BigDecimal.valueOf(100), MC);

                PortfolioPosition position = new PortfolioPosition();
                position.setAsset(asset);
                position.setPositionDate(current);
                position.setQuantity(currentQuantity);
                position.setQuotaValue(quotaValue);
                position.setQuotaQuantity(quotaQuantity);
                position.setMarketValue(marketValue);
                position.setGrossReturn(dailyGross);
                position.setCumulativeGrossReturn(cumulativeGrossReturn);
                position.setReturnPct(returnPct);

                portfolioPositionRepository.save(position);
            }

            // Update previous price for next iteration
            if (todayPrice != null) {
                previousPrice = todayPrice;
            }

            current = current.plusDays(1);
        }
    }

    /**
     * Recalculate the overall portfolio summary day by day.
     */
    @Transactional
    public void recalculatePortfolioSummary(LocalDate startDate, LocalDate endDate) {
        log.info("Recalculating portfolio summary from {} to {}", startDate, endDate);

        portfolioSummaryRepository.deleteBySummaryDateGreaterThanEqual(startDate);

        BigDecimal portfolioQuotaValue = null;
        BigDecimal portfolioQuotaQuantity = BigDecimal.ZERO;
        BigDecimal cumulativeGrossReturn = BigDecimal.ZERO;
        BigDecimal previousTotalValue = null;

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            List<PortfolioPosition> positions = portfolioPositionRepository
                    .findByPositionDateOrderByAssetAsc(current);

            if (positions.isEmpty()) {
                current = current.plusDays(1);
                continue;
            }

            BigDecimal totalMarketValue = BigDecimal.ZERO;
            for (PortfolioPosition pos : positions) {
                if (pos.getMarketValue() != null) {
                    totalMarketValue = totalMarketValue.add(pos.getMarketValue());
                }
            }

            if (portfolioQuotaValue == null) {
                // Initialize portfolio quota
                portfolioQuotaValue = INITIAL_QUOTA_VALUE;
                portfolioQuotaQuantity = totalMarketValue.divide(portfolioQuotaValue, SCALE, RoundingMode.HALF_UP);
            } else if (previousTotalValue != null && previousTotalValue.compareTo(BigDecimal.ZERO) > 0) {
                // Calculate today's total value change as return
                // We need to handle inflows/outflows
                BigDecimal expectedValueWithoutFlows = previousTotalValue;

                // Check for movements today that represent inflows/outflows
                List<Movement> todayMovements = movementRepository
                        .findByMovementDateOrderByMovementDateAsc(current);
                BigDecimal netFlow = BigDecimal.ZERO;
                for (Movement m : todayMovements) {
                    BigDecimal movementValue = m.getQuantity().multiply(m.getPrice(), MC);
                    if (m.getOperation() == OperationType.BUY) {
                        netFlow = netFlow.add(movementValue);
                    } else if (m.getOperation() == OperationType.SELL) {
                        netFlow = netFlow.subtract(movementValue);
                    }
                }

                // Return = (totalMarketValue - netFlow) / previousTotalValue
                BigDecimal adjustedValue = totalMarketValue.subtract(netFlow);
                if (previousTotalValue.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal returnRatio = adjustedValue.divide(previousTotalValue, SCALE, RoundingMode.HALF_UP);
                    portfolioQuotaValue = portfolioQuotaValue.multiply(returnRatio, MC);
                }

                // Adjust quota quantity for flows
                if (netFlow.compareTo(BigDecimal.ZERO) != 0 && portfolioQuotaValue.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal flowQuotas = netFlow.divide(portfolioQuotaValue, SCALE, RoundingMode.HALF_UP);
                    portfolioQuotaQuantity = portfolioQuotaQuantity.add(flowQuotas);
                }
            }

            BigDecimal dailyGrossReturn = BigDecimal.ZERO;
            if (previousTotalValue != null) {
                // Gross return for the day includes price changes but not flows
                List<Movement> todayMovements = movementRepository
                        .findByMovementDateOrderByMovementDateAsc(current);
                BigDecimal netFlow = BigDecimal.ZERO;
                for (Movement m : todayMovements) {
                    BigDecimal movementValue = m.getQuantity().multiply(m.getPrice(), MC);
                    if (m.getOperation() == OperationType.BUY) {
                        netFlow = netFlow.add(movementValue);
                    } else if (m.getOperation() == OperationType.SELL) {
                        netFlow = netFlow.subtract(movementValue);
                    }
                }
                dailyGrossReturn = totalMarketValue.subtract(previousTotalValue).subtract(netFlow);
            }
            cumulativeGrossReturn = cumulativeGrossReturn.add(dailyGrossReturn);

            BigDecimal returnPct = portfolioQuotaValue != null
                    ? portfolioQuotaValue.divide(INITIAL_QUOTA_VALUE, SCALE, RoundingMode.HALF_UP)
                            .subtract(BigDecimal.ONE)
                            .multiply(BigDecimal.valueOf(100), MC)
                    : BigDecimal.ZERO;

            PortfolioSummary summary = new PortfolioSummary();
            summary.setSummaryDate(current);
            summary.setTotalMarketValue(totalMarketValue);
            summary.setTotalQuotaValue(portfolioQuotaValue);
            summary.setTotalQuotaQuantity(portfolioQuotaQuantity);
            summary.setDailyGrossReturn(dailyGrossReturn);
            summary.setCumulativeGrossReturn(cumulativeGrossReturn);
            summary.setReturnPct(returnPct);

            portfolioSummaryRepository.save(summary);

            previousTotalValue = totalMarketValue;
            current = current.plusDays(1);
        }
    }

    /**
     * Get the close price for an asset on a given date.
     * Falls back to the most recent available price.
     */
    private BigDecimal getClosePrice(Asset asset, LocalDate date) {
        Optional<DailyPrice> price = dailyPriceRepository.findByAssetAndPriceDate(asset, date);
        if (price.isPresent()) {
            return price.get().getClosePrice();
        }

        // Fall back to most recent price
        List<DailyPrice> prices = dailyPriceRepository.findLatestPriceForAsset(asset, date);
        if (!prices.isEmpty()) {
            return prices.get(0).getClosePrice();
        }

        return null;
    }

    /**
     * Get current portfolio summary (latest).
     */
    public PortfolioSummaryDTO getCurrentPortfolioSummary() {
        List<PortfolioSummary> summaries = portfolioSummaryRepository.findLatestSummary();
        if (summaries.isEmpty()) {
            return new PortfolioSummaryDTO();
        }

        PortfolioSummary latest = summaries.get(0);
        PortfolioSummaryDTO dto = mapSummaryToDTO(latest);

        // Get individual positions for the same date
        List<PortfolioPosition> positions = portfolioPositionRepository
                .findByPositionDateOrderByAssetAsc(latest.getSummaryDate());
        List<PortfolioPositionDTO> positionDTOs = positions.stream()
                .map(this::mapPositionToDTO)
                .collect(Collectors.toList());
        dto.setPositions(positionDTOs);

        return dto;
    }

    /**
     * Get portfolio history (all summaries).
     */
    public List<PortfolioSummaryDTO> getPortfolioHistory() {
        return portfolioSummaryRepository.findAllByOrderBySummaryDateAsc()
                .stream()
                .map(this::mapSummaryToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get position history for a specific asset.
     */
    public List<PortfolioPositionDTO> getAssetPositionHistory(String ticker) {
        Asset asset = assetRepository.findByTicker(ticker)
                .orElseThrow(() -> new RuntimeException("Asset not found: " + ticker));

        return portfolioPositionRepository.findByAssetOrderByPositionDateAsc(asset)
                .stream()
                .map(this::mapPositionToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get latest positions for all assets.
     */
    public List<PortfolioPositionDTO> getLatestPositions() {
        return portfolioPositionRepository.findLatestPositions()
                .stream()
                .map(this::mapPositionToDTO)
                .collect(Collectors.toList());
    }

    private PortfolioSummaryDTO mapSummaryToDTO(PortfolioSummary summary) {
        PortfolioSummaryDTO dto = new PortfolioSummaryDTO();
        dto.setSummaryDate(summary.getSummaryDate());
        dto.setTotalMarketValue(summary.getTotalMarketValue());
        dto.setTotalQuotaValue(summary.getTotalQuotaValue());
        dto.setTotalQuotaQuantity(summary.getTotalQuotaQuantity());
        dto.setDailyGrossReturn(summary.getDailyGrossReturn());
        dto.setCumulativeGrossReturn(summary.getCumulativeGrossReturn());
        dto.setReturnPct(summary.getReturnPct());
        return dto;
    }

    private PortfolioPositionDTO mapPositionToDTO(PortfolioPosition position) {
        PortfolioPositionDTO dto = new PortfolioPositionDTO();
        Asset asset = position.getAsset();
        dto.setTicker(asset.getTicker());
        dto.setAssetName(asset.getName());
        dto.setPositionDate(position.getPositionDate());
        dto.setQuantity(position.getQuantity());
        dto.setQuotaValue(position.getQuotaValue());
        dto.setQuotaQuantity(position.getQuotaQuantity());
        dto.setMarketValue(position.getMarketValue());
        dto.setGrossReturn(position.getGrossReturn());
        dto.setCumulativeGrossReturn(position.getCumulativeGrossReturn());
        dto.setReturnPct(position.getReturnPct());

        // Get current price
        List<DailyPrice> latestPrices = dailyPriceRepository.findLatestPriceForAsset(asset, position.getPositionDate());
        if (!latestPrices.isEmpty()) {
            dto.setCurrentPrice(latestPrices.get(0).getClosePrice());
        }

        return dto;
    }
}
