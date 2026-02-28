package com.portfolio.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "event_type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private EventType eventType;

    @Column(name = "inplit_split_factor", precision = 18, scale = 8)
    private BigDecimal inplitSplitFactor;

    @Column(name = "bonification_quantity", precision = 18, scale = 8)
    private BigDecimal bonificationQuantity;

    @Column(name = "dividend_value", precision = 18, scale = 8)
    private BigDecimal dividendValue;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Asset getAsset() { return asset; }
    public void setAsset(Asset asset) { this.asset = asset; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }
    public BigDecimal getInplitSplitFactor() { return inplitSplitFactor; }
    public void setInplitSplitFactor(BigDecimal inplitSplitFactor) { this.inplitSplitFactor = inplitSplitFactor; }
    public BigDecimal getBonificationQuantity() { return bonificationQuantity; }
    public void setBonificationQuantity(BigDecimal bonificationQuantity) { this.bonificationQuantity = bonificationQuantity; }
    public BigDecimal getDividendValue() { return dividendValue; }
    public void setDividendValue(BigDecimal dividendValue) { this.dividendValue = dividendValue; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
