package com.example.produto.repository;

import com.example.produto.model.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    
    // Custom query to find products by name, case insensitive
    List<Produto> findByNomeContainingIgnoreCase(String nome);
    
    // Custom query to find products by price range
    @Query("SELECT p FROM Produto p WHERE p.preco BETWEEN :minPrice AND :maxPrice")
    List<Produto> findByPrecoBetween(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    
    // Custom query to find products with low stock
    @Query("SELECT p FROM Produto p WHERE p.estoque < :threshold")
    List<Produto> findByEstoqueLessThan(@Param("threshold") Integer threshold);
    
    // Custom query to find products with pagination and ordering
    @Query("SELECT p FROM Produto p WHERE " +
           "(:nome IS NULL OR LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) " +
           "AND (:minPrice IS NULL OR p.preco >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.preco <= :maxPrice)")
    Page<Produto> findProdutosFiltrados(
            @Param("nome") String nome,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );
    
    // Query to get total value of inventory
    @Query("SELECT SUM(p.preco * p.estoque) FROM Produto p")
    BigDecimal getTotalValorInventario();
}