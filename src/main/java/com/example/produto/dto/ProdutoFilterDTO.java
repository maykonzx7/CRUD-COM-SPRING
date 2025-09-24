package com.example.produto.dto;

import java.math.BigDecimal;

public class ProdutoFilterDTO {
    
    private String nome;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    
    public ProdutoFilterDTO() {}
    
    // Getters and setters
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public BigDecimal getMinPrice() {
        return minPrice;
    }
    
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }
    
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }
    
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }
}