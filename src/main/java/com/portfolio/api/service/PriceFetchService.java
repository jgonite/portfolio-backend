package com.portfolio.api.service;

import com.portfolio.api.entity.Asset;
import com.portfolio.api.entity.DailyPrice;
import com.portfolio.api.repository.AssetRepository;
import com.portfolio.api.repository.DailyPriceRepository;
import com.portfolio.api.repository.MovementRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class PriceFetchService {

    private static final Logger log = LoggerFactory.getLogger(PriceFetchService.class);
    private static final String YAHOO_FINANCE_URL = "https://query1.finance.yahoo.com/v8/finance/chart/%s?range=5d&interval=1d";

    private final AssetRepository assetRepository;
    private final DailyPriceRepository dailyPriceRepository;
    private final MovementRepository movementRepository;

    public PriceFetchService(AssetRepository assetRepository,
                             DailyPriceRepository dailyPriceRepository,
                             MovementRepository movementRepository) {
        this.assetRepository = assetRepository;
        this.dailyPriceRepository = dailyPriceRepository;
        this.movementRepository = movementRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("Application started - checking for missing prices...");
        fetchMissingPrices();
    }

    @Scheduled(cron = "${app.price-fetch.cron:0 0 7 * * MON-FRI}")
    public void scheduledPriceFetch() {
        log.info("Scheduled price fetch running...");
        fetchMissingPrices();
    }

    @Transactional
    public void fetchMissingPrices() {
        List<Asset> portfolioAssets = movementRepository.findDistinctAssets();

        if (portfolioAssets.isEmpty()) {
            log.info("No assets in portfolio, skipping price fetch.");
            return;
        }

        LocalDate yesterday = getLastBusinessDay();
        log.info("Checking prices for {} assets up to {}", portfolioAssets.size(), yesterday);

        for (Asset asset : portfolioAssets) {
            try {
                if (!dailyPriceRepository.existsByAssetAndPriceDate(asset, yesterday)) {
                    log.info("Fetching price for {} on {}", asset.getTicker(), yesterday);
                    fetchPriceFromYahoo(asset, yesterday);
                } else {
                    log.debug("Price already exists for {} on {}", asset.getTicker(), yesterday);
                }
            } catch (Exception e) {
                log.error("Error fetching price for {}: {}", asset.getTicker(), e.getMessage(), e);
            }
        }
    }

    public void fetchPriceFromYahoo(Asset asset, LocalDate targetDate) {
        String ticker = asset.getTicker();
        // Ensure the ticker has .SA suffix for Brazilian stocks
        if (!ticker.endsWith(".SA")) {
            ticker = ticker + ".SA";
        }

        try {
            // Use Yahoo Finance's chart API endpoint (publicly accessible)
            String url = String.format(YAHOO_FINANCE_URL, ticker);
            Document doc = Jsoup.connect(url)
                    .ignoreContentType(true)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(15000)
                    .get();

            String jsonBody = doc.body().text();
            BigDecimal closePrice = parseClosePrice(jsonBody, targetDate);

            if (closePrice != null) {
                DailyPrice dailyPrice = new DailyPrice();
                dailyPrice.setAsset(asset);
                dailyPrice.setPriceDate(targetDate);
                dailyPrice.setClosePrice(closePrice);
                dailyPriceRepository.save(dailyPrice);
                log.info("Saved price for {} on {}: {}", asset.getTicker(), targetDate, closePrice);
            } else {
                log.warn("Could not parse close price for {} on {}", asset.getTicker(), targetDate);
                // Fallback: try scraping Yahoo Finance history page
                fetchPriceFromYahooHistoryPage(asset, targetDate);
            }
        } catch (Exception e) {
            log.error("Error fetching price from Yahoo chart API for {}: {}", ticker, e.getMessage());
            // Fallback: try scraping the history page
            try {
                fetchPriceFromYahooHistoryPage(asset, targetDate);
            } catch (Exception ex) {
                log.error("Fallback scraping also failed for {}: {}", ticker, ex.getMessage());
            }
        }
    }

    private void fetchPriceFromYahooHistoryPage(Asset asset, LocalDate targetDate) throws Exception {
        String ticker = asset.getTicker();
        if (!ticker.endsWith(".SA")) {
            ticker = ticker + ".SA";
        }

        long period1 = targetDate.minusDays(5).atStartOfDay(ZoneId.of("America/Sao_Paulo"))
                .toEpochSecond();
        long period2 = targetDate.plusDays(1).atStartOfDay(ZoneId.of("America/Sao_Paulo"))
                .toEpochSecond();

        String url = String.format(
                "https://finance.yahoo.com/quote/%s/history/?period1=%d&period2=%d",
                ticker, period1, period2);

        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept-Language", "en-US,en;q=0.9")
                .timeout(15000)
                .get();

        Elements rows = doc.select("table tbody tr");
        for (Element row : rows) {
            Elements cells = row.select("td");
            if (cells.size() >= 5) {
                String closePriceStr = cells.get(4).text().replace(",", "");
                try {
                    BigDecimal closePrice = new BigDecimal(closePriceStr);
                    if (!dailyPriceRepository.existsByAssetAndPriceDate(asset, targetDate)) {
                        DailyPrice dailyPrice = new DailyPrice();
                        dailyPrice.setAsset(asset);
                        dailyPrice.setPriceDate(targetDate);
                        dailyPrice.setClosePrice(closePrice);
                        dailyPriceRepository.save(dailyPrice);
                        log.info("Saved price (fallback) for {} on {}: {}", asset.getTicker(), targetDate, closePrice);
                    }
                    return;
                } catch (NumberFormatException ignored) {
                    // Skip non-numeric rows (dividends, splits, etc.)
                }
            }
        }
        log.warn("No price found from history page for {} on {}", asset.getTicker(), targetDate);
    }

    private BigDecimal parseClosePrice(String json, LocalDate targetDate) {
        try {
            // Simple JSON parsing for Yahoo Finance chart API response
            // Response format: {"chart":{"result":[{"indicators":{"quote":[{"close":[...]}]}}]}}
            int closeIdx = json.indexOf("\"close\":[");
            if (closeIdx == -1) return null;

            String closeSection = json.substring(closeIdx + 9);
            int endIdx = closeSection.indexOf("]");
            if (endIdx == -1) return null;

            String[] values = closeSection.substring(0, endIdx).split(",");
            if (values.length == 0) return null;

            // Take the last non-null value (most recent close)
            for (int i = values.length - 1; i >= 0; i--) {
                String val = values[i].trim();
                if (!val.equals("null") && !val.isEmpty()) {
                    return new BigDecimal(val);
                }
            }
        } catch (Exception e) {
            log.error("Error parsing JSON response: {}", e.getMessage());
        }
        return null;
    }

    private LocalDate getLastBusinessDay() {
        LocalDate date = LocalDate.now(ZoneId.of("America/Sao_Paulo")).minusDays(1);
        while (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            date = date.minusDays(1);
        }
        return date;
    }

    /**
     * Manually trigger price fetch for a specific asset and date range.
     */
    @Transactional
    public void fetchPricesForAsset(String ticker, LocalDate startDate, LocalDate endDate) {
        Asset asset = assetRepository.findByTicker(ticker)
                .orElseThrow(() -> new RuntimeException("Asset not found: " + ticker));

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            if (current.getDayOfWeek() != DayOfWeek.SATURDAY
                    && current.getDayOfWeek() != DayOfWeek.SUNDAY
                    && !dailyPriceRepository.existsByAssetAndPriceDate(asset, current)) {
                try {
                    fetchPriceFromYahoo(asset, current);
                    Thread.sleep(1000); // Rate limiting
                } catch (Exception e) {
                    log.error("Error fetching price for {} on {}: {}", ticker, current, e.getMessage());
                }
            }
            current = current.plusDays(1);
        }
    }
}
