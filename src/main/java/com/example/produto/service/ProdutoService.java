package com.example.produto.service;

import com.example.produto.dto.CurrencyConversionDTO;
import com.example.produto.exception.BusinessRuleException;
import com.example.produto.exception.ResourceNotFoundException;
import com.example.produto.model.Produto;
import com.example.produto.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProdutoService {
    
    @Autowired
    private ProdutoRepository produtoRepository;
    
    @Autowired
    private CurrencyService currencyService;
    
    public List<Produto> findAll() {
        return produtoRepository.findAll();
    }
    
    public Page<Produto> findAll(Pageable pageable) {
        return produtoRepository.findAll(pageable);
    }
    
    public Optional<Produto> findById(Long id) {
        return produtoRepository.findById(id);
    }
    
    public Produto save(Produto produto) {
        validateBusinessRules(produto);
        return produtoRepository.save(produto);
    }
    
    public Produto update(Long id, Produto produto) {
        Optional<Produto> existingProduto = produtoRepository.findById(id);
        
        if (existingProduto.isEmpty()) {
            throw new ResourceNotFoundException("Produto não encontrado com ID: " + id);
        }
        
        // Preserve the original ID and creation date
        produto.setId(id);
        produto.setDataCriacao(existingProduto.get().getDataCriacao());
        
        validateBusinessRules(produto);
        return produtoRepository.save(produto);
    }
    
    public void deleteById(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Produto não encontrado com ID: " + id);
        }
        produtoRepository.deleteById(id);
    }
    
    public List<Produto> findByNomeContaining(String nome) {
        return produtoRepository.findByNomeContainingIgnoreCase(nome);
    }
    
    public List<Produto> findByPrecoBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return produtoRepository.findByPrecoBetween(minPrice, maxPrice);
    }
    
    public List<Produto> findByEstoqueLessThan(Integer threshold) {
        return produtoRepository.findByEstoqueLessThan(threshold);
    }
    
    public Page<Produto> findProdutosFiltrados(String nome, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return produtoRepository.findProdutosFiltrados(nome, minPrice, maxPrice, pageable);
    }
    
    public BigDecimal getTotalValorInventario() {
        return produtoRepository.getTotalValorInventario();
    }
    
    public Produto getProdutoComPrecoConvertido(Long id, String targetCurrency) {
        Optional<Produto> produtoOpt = produtoRepository.findById(id);
        
        if (produtoOpt.isPresent()) {
            Produto produto = produtoOpt.get();
            
            // Convert the price using the currency service
            CurrencyConversionDTO conversion = currencyService.convertCurrency("USD", targetCurrency, produto.getPreco());
            
            // Create a new Produto with the converted price
            Produto produtoComPrecoConvertido = new Produto();
            produtoComPrecoConvertido.setId(produto.getId());
            produtoComPrecoConvertido.setNome(produto.getNome());
            produtoComPrecoConvertido.setPreco(conversion.getConvertedAmount());
            produtoComPrecoConvertido.setEstoque(produto.getEstoque());
            produtoComPrecoConvertido.setDataCriacao(produto.getDataCriacao());
            produtoComPrecoConvertido.setDataAtualizacao(produto.getDataAtualizacao());
            
            return produtoComPrecoConvertido;
        }
        
        throw new ResourceNotFoundException("Produto não encontrado com ID: " + id);
    }
    
    private void validateBusinessRules(Produto produto) {
        // Business rule: Prevent negative stock
        if (produto.getEstoque() < 0) {
            throw new BusinessRuleException("Estoque não pode ser negativo");
        }
        
        // Business rule: Prevent very high prices
        if (produto.getPreco().compareTo(new BigDecimal("999999.99")) > 0) {
            throw new BusinessRuleException("Preço não pode ser superior a 999.999,99");
        }
        
        // Business rule: Product name length
        if (produto.getNome().length() > 255) {
            throw new BusinessRuleException("Nome do produto não pode ter mais de 255 caracteres");
        }
        
        // Business rule: Check for duplicate names (case insensitive)
        List<Produto> produtosExistentes = produtoRepository.findByNomeContainingIgnoreCase(produto.getNome());
        for (Produto p : produtosExistentes) {
            if (!p.getId().equals(produto.getId()) && p.getNome().equalsIgnoreCase(produto.getNome())) {
                throw new BusinessRuleException("Já existe um produto com este nome: " + produto.getNome());
            }
        }
    }
}