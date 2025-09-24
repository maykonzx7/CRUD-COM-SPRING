package com.example.produto.dto;

import java.math.BigDecimal;
import java.util.Map;

public class CurrencyConversionDTO {
    
    private String base;
    private String target;
    private BigDecimal amount;
    private BigDecimal convertedAmount;
    private BigDecimal rate;
    
    public CurrencyConversionDTO() {}
    
    public CurrencyConversionDTO(String base, String target, BigDecimal amount, BigDecimal convertedAmount, BigDecimal rate) {
        this.base = base;
        this.target = target;
        this.amount = amount;
        this.convertedAmount = convertedAmount;
        this.rate = rate;
    }
    
    // Getters and setters
    public String getBase() {
        return base;
    }
    
    public void setBase(String base) {
        this.base = base;
    }
    
    public String getTarget() {
        return target;
    }
    
    public void setTarget(String target) {
        this.target = target;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public BigDecimal getConvertedAmount() {
        return convertedAmount;
    }
    
    public void setConvertedAmount(BigDecimal convertedAmount) {
        this.convertedAmount = convertedAmount;
    }
    
    public BigDecimal getRate() {
        return rate;
    }
    
    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }
}