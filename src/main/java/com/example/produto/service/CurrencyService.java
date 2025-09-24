package com.example.produto.service;

import com.example.produto.dto.CurrencyConversionDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
public class CurrencyService {
    
    @Value("${external.api.currency.url}")
    private String currencyApiUrl;
    
    private final RestTemplate restTemplate;
    
    public CurrencyService() {
        this.restTemplate = new RestTemplate();
    }
    
    public CurrencyConversionDTO convertCurrency(String fromCurrency, String toCurrency, BigDecimal amount) {
        try {
            // Using ExchangeRate API - free tier
            String url = currencyApiUrl + "/" + fromCurrency;
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            if (response != null && response.containsKey("rates")) {
                Map<String, Object> rates = (Map<String, Object>) response.get("rates");
                
                if (rates.containsKey(toCurrency.toUpperCase())) {
                    BigDecimal rate = new BigDecimal(rates.get(toCurrency.toUpperCase()).toString());
                    BigDecimal convertedAmount = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
                    
                    return new CurrencyConversionDTO(fromCurrency, toCurrency, amount, convertedAmount, rate);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao converter moeda: " + e.getMessage());
        }
        
        throw new RuntimeException("Taxa de câmbio não encontrada para " + toCurrency);
    }
}