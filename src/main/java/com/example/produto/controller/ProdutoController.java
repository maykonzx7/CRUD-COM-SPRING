package com.example.produto.controller;

import com.example.produto.dto.ProdutoFilterDTO;
import com.example.produto.dto.ProdutoRequestDTO;
import com.example.produto.dto.ProdutoResponseDTO;
import com.example.produto.model.Produto;
import com.example.produto.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/produtos")
@CrossOrigin(origins = "*")
public class ProdutoController {
    
    @Autowired
    private ProdutoService produtoService;
    
    // GET /api/produtos - Get all produtos with optional pagination
    @GetMapping
    public ResponseEntity<Page<ProdutoResponseDTO>> getAllProdutos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        
        Sort sort = direction.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : 
                Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Produto> produtosPage = produtoService.findProdutosFiltrados(nome, minPrice, maxPrice, pageable);
        
        Page<ProdutoResponseDTO> produtosResponse = produtosPage.map(this::convertToResponseDTO);
        
        return ResponseEntity.ok(produtosResponse);
    }
    
    // GET /api/produtos/{id} - Get a specific produto by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> getProdutoById(@PathVariable Long id) {
        return produtoService.findById(id)
                .map(produto -> ResponseEntity.ok(convertToResponseDTO(produto)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    // POST /api/produtos - Create a new produto
    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> createProduto(@Valid @RequestBody ProdutoRequestDTO produtoRequest) {
        Produto produto = new Produto();
        produto.setNome(produtoRequest.getNome());
        produto.setPreco(produtoRequest.getPreco());
        produto.setEstoque(produtoRequest.getEstoque());
        
        Produto savedProduto = produtoService.save(produto);
        ProdutoResponseDTO response = convertToResponseDTO(savedProduto);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    // PUT /api/produtos/{id} - Update a existing produto
    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> updateProduto(
            @PathVariable Long id, 
            @Valid @RequestBody ProdutoRequestDTO produtoRequest) {
        
        Produto produto = new Produto();
        produto.setNome(produtoRequest.getNome());
        produto.setPreco(produtoRequest.getPreco());
        produto.setEstoque(produtoRequest.getEstoque());
        
        try {
            Produto updatedProduto = produtoService.update(id, produto);
            ProdutoResponseDTO response = convertToResponseDTO(updatedProduto);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // DELETE /api/produtos/{id} - Delete a produto
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduto(@PathVariable Long id) {
        try {
            produtoService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // GET /api/produtos/busca/nome/{nome} - Find produtos by name
    @GetMapping("/busca/nome/{nome}")
    public ResponseEntity<List<ProdutoResponseDTO>> getProdutosByNome(@PathVariable String nome) {
        List<Produto> produtos = produtoService.findByNomeContaining(nome);
        List<ProdutoResponseDTO> response = produtos.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    // GET /api/produtos/busca/preco - Find produtos by price range
    @GetMapping("/busca/preco")
    public ResponseEntity<List<ProdutoResponseDTO>> getProdutosByPriceRange(
            @RequestParam BigDecimal minPrice, 
            @RequestParam BigDecimal maxPrice) {
        List<Produto> produtos = produtoService.findByPrecoBetween(minPrice, maxPrice);
        List<ProdutoResponseDTO> response = produtos.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    // GET /api/produtos/estoque-baixo/{threshold} - Find produtos with low stock
    @GetMapping("/estoque-baixo/{threshold}")
    public ResponseEntity<List<ProdutoResponseDTO>> getProdutosWithLowStock(@PathVariable Integer threshold) {
        List<Produto> produtos = produtoService.findByEstoqueLessThan(threshold);
        List<ProdutoResponseDTO> response = produtos.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    // GET /api/produtos/valor-total-inventario - Get total inventory value
    @GetMapping("/valor-total-inventario")
    public ResponseEntity<BigDecimal> getTotalValorInventario() {
        BigDecimal totalValor = produtoService.getTotalValorInventario();
        return ResponseEntity.ok(totalValor != null ? totalValor : BigDecimal.ZERO);
    }
    
    // GET /api/produtos/{id}/preco-convertido - Get produto with converted price
    @GetMapping("/{id}/preco-convertido")
    public ResponseEntity<ProdutoResponseDTO> getProdutoWithConvertedPrice(
            @PathVariable Long id,
            @RequestParam(defaultValue = "BRL") String currency) {
        try {
            Produto produto = produtoService.getProdutoComPrecoConvertido(id, currency);
            ProdutoResponseDTO response = convertToResponseDTO(produto);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Helper method to convert Produto entity to ProdutoResponseDTO
    private ProdutoResponseDTO convertToResponseDTO(Produto produto) {
        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                produto.getEstoque(),
                produto.getDataCriacao(),
                produto.getDataAtualizacao()
        );
    }
}