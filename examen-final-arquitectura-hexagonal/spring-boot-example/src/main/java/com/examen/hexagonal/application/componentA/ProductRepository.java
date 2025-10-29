package com.examen.hexagonal.application.componentA;

import com.examen.hexagonal.domain.componentA.Product;
import com.examen.hexagonal.domain.componentA.ProductId;
import java.util.List;
import java.util.Optional;

/**
 * 🔌 Puerto Secundario - ProductRepository
 * Define el contrato para la persistencia de productos.
 * Este puerto será implementado por la capa de infraestructura.
 * 
 * Características:
 * - Interface definida en la aplicación
 * - Orientada a necesidades de persistencia
 * - Independiente de tecnología específica de BD
 * - Expresada en términos del dominio
 */
public interface ProductRepository {
    
    /**
     * Persiste un nuevo producto o actualiza uno existente
     */
    Product save(Product product);
    
    /**
     * Busca un producto por su identificador único
     */
    Optional<Product> findById(ProductId productId);
    
    /**
     * Busca productos por nombre (búsqueda parcial, case-insensitive)
     */
    List<Product> findByNameContaining(String namePattern);
    
    /**
     * Busca productos por categoría
     */
    List<Product> findByCategory(String category);
    
    /**
     * Obtiene todos los productos activos con stock mayor a 0
     */
    List<Product> findAvailableProducts();
    
    /**
     * Obtiene todos los productos del sistema
     */
    List<Product> findAll();
    
    /**
     * Verifica si existe un producto con el ID dado
     */
    boolean existsById(ProductId productId);
    
    /**
     * Elimina un producto (generalmente soft delete)
     */
    void deleteById(ProductId productId);
    
    /**
     * Cuenta el total de productos activos
     */
    long countActiveProducts();
    
    /**
     * Busca productos con stock bajo (cantidad menor al mínimo)
     */
    List<Product> findLowStockProducts(int minimumStock);
}