package com.portfolio.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EventDTO {
    private Long id;
    private String ticker;
    private LocalDate eventDate;
    private String eventType;
    private BigDecimal inplitSplitFactor;
    private BigDecimal bonificationQuantity;
    private BigDecimal dividendValue;

    public EventDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public BigDecimal getInplitSplitFactor() { return inplitSplitFactor; }
    public void setInplitSplitFactor(BigDecimal inplitSplitFactor) { this.inplitSplitFactor = inplitSplitFactor; }
    public BigDecimal getBonificationQuantity() { return bonificationQuantity; }
    public void setBonificationQuantity(BigDecimal bonificationQuantity) { this.bonificationQuantity = bonificationQuantity; }
    public BigDecimal getDividendValue() { return dividendValue; }
    public void setDividendValue(BigDecimal dividendValue) { this.dividendValue = dividendValue; }
}
