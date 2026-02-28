package com.portfolio.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PortfolioSummaryDTO {
    private LocalDate summaryDate;
    private BigDecimal totalMarketValue;
    private BigDecimal totalQuotaValue;
    private BigDecimal totalQuotaQuantity;
    private BigDecimal dailyGrossReturn;
    private BigDecimal cumulativeGrossReturn;
    private BigDecimal returnPct;
    private List<PortfolioPositionDTO> positions;

    public PortfolioSummaryDTO() {}

    public LocalDate getSummaryDate() { return summaryDate; }
    public void setSummaryDate(LocalDate summaryDate) { this.summaryDate = summaryDate; }
    public BigDecimal getTotalMarketValue() { return totalMarketValue; }
    public void setTotalMarketValue(BigDecimal totalMarketValue) { this.totalMarketValue = totalMarketValue; }
    public BigDecimal getTotalQuotaValue() { return totalQuotaValue; }
    public void setTotalQuotaValue(BigDecimal totalQuotaValue) { this.totalQuotaValue = totalQuotaValue; }
    public BigDecimal getTotalQuotaQuantity() { return totalQuotaQuantity; }
    public void setTotalQuotaQuantity(BigDecimal totalQuotaQuantity) { this.totalQuotaQuantity = totalQuotaQuantity; }
    public BigDecimal getDailyGrossReturn() { return dailyGrossReturn; }
    public void setDailyGrossReturn(BigDecimal dailyGrossReturn) { this.dailyGrossReturn = dailyGrossReturn; }
    public BigDecimal getCumulativeGrossReturn() { return cumulativeGrossReturn; }
    public void setCumulativeGrossReturn(BigDecimal cumulativeGrossReturn) { this.cumulativeGrossReturn = cumulativeGrossReturn; }
    public BigDecimal getReturnPct() { return returnPct; }
    public void setReturnPct(BigDecimal returnPct) { this.returnPct = returnPct; }
    public List<PortfolioPositionDTO> getPositions() { return positions; }
    public void setPositions(List<PortfolioPositionDTO> positions) { this.positions = positions; }
}
