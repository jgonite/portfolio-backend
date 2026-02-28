package com.portfolio.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MovementDTO {
    private Long id;
    private String ticker;
    private LocalDate movementDate;
    private String operation;
    private BigDecimal quantity;
    private BigDecimal price;
    private String source;

    public MovementDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }
    public LocalDate getMovementDate() { return movementDate; }
    public void setMovementDate(LocalDate movementDate) { this.movementDate = movementDate; }
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
