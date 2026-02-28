package com.portfolio.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio_summary")
public class PortfolioSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "summary_date", nullable = false, unique = true)
    private LocalDate summaryDate;

    @Column(name = "total_market_value", precision = 18, scale = 8)
    private BigDecimal totalMarketValue;

    @Column(name = "total_quota_value", precision = 18, scale = 8)
    private BigDecimal totalQuotaValue;

    @Column(name = "total_quota_quantity", precision = 18, scale = 8)
    private BigDecimal totalQuotaQuantity;

    @Column(name = "daily_gross_return", precision = 18, scale = 8)
    private BigDecimal dailyGrossReturn;

    @Column(name = "cumulative_gross_return", precision = 18, scale = 8)
    private BigDecimal cumulativeGrossReturn;

    @Column(name = "return_pct", precision = 18, scale = 8)
    private BigDecimal returnPct;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
