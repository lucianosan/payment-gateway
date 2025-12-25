package com.ionic.payment.infrastructure.adapters.input.rest;

import java.math.BigDecimal;

public class PaymentRequest {
    private BigDecimal amount;
    private String currency;
    private String description;
    private String method;

    // Getters e Setters
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
}
