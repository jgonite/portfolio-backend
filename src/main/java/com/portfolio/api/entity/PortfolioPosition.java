package com.portfolio.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio_positions", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"asset_id", "position_date"})
})
public class PortfolioPosition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "position_date", nullable = false)
    private LocalDate positionDate;

    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal quantity;

    @Column(name = "quota_value", nullable = false, precision = 18, scale = 8)
    private BigDecimal quotaValue;

    @Column(name = "quota_quantity", nullable = false, precision = 18, scale = 8)
    private BigDecimal quotaQuantity;

    @Column(name = "market_value", precision = 18, scale = 8)
    private BigDecimal marketValue;

    @Column(name = "gross_return", precision = 18, scale = 8)
    private BigDecimal grossReturn;

    @Column(name = "cumulative_gross_return", precision = 18, scale = 8)
    private BigDecimal cumulativeGrossReturn;

    @Column(name = "return_pct", precision = 18, scale = 8)
    private BigDecimal returnPct;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Asset getAsset() { return asset; }
    public void setAsset(Asset asset) { this.asset = asset; }
    public LocalDate getPositionDate() { return positionDate; }
    public void setPositionDate(LocalDate positionDate) { this.positionDate = positionDate; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
