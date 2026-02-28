package com.portfolio.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PortfolioPositionDTO {
    private String ticker;
    private String assetName;
    private LocalDate positionDate;
    private BigDecimal quantity;
    private BigDecimal currentPrice;
    private BigDecimal quotaValue;
    private BigDecimal quotaQuantity;
    private BigDecimal marketValue;
    private BigDecimal grossReturn;
    private BigDecimal cumulativeGrossReturn;
    private BigDecimal returnPct;

    public PortfolioPositionDTO() {}

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }
    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }
    public LocalDate getPositionDate() { return positionDate; }
    public void setPositionDate(LocalDate positionDate) { this.positionDate = positionDate; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    public BigDecimal getQuotaValue() { return quotaValue; }
    public void setQuotaValue(BigDecimal quotaValue) { this.quotaValue = quotaValue; }
    public BigDecimal getQuotaQuantity() { return quotaQuantity; }
    public void setQuotaQuantity(BigDecimal quotaQuantity) { this.quotaQuantity = quotaQuantity; }
    public BigDecimal getMarketValue() { return marketValue; }
    public void setMarketValue(BigDecimal marketValue) { this.marketValue = marketValue; }
    public BigDecimal getGrossReturn() { return grossReturn; }
    public void setGrossReturn(BigDecimal grossReturn) { this.grossReturn = grossReturn; }
    public BigDecimal getCumulativeGrossReturn() { return cumulativeGrossReturn; }
    public void setCumulativeGrossReturn(BigDecimal cumulativeGrossReturn) { this.cumulativeGrossReturn = cumulativeGrossReturn; }
    public BigDecimal getReturnPct() { return returnPct; }
    public void setReturnPct(BigDecimal returnPct) { this.returnPct = returnPct; }
}
